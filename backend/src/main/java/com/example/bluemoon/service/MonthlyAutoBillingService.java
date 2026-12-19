package com.example.bluemoon.service;

import com.example.bluemoon.config.TimeConfig;
import com.example.bluemoon.dto.FeeNoticeRequest;
import com.example.bluemoon.dto.NotificationBatchResponse;
import com.example.bluemoon.exception.AlreadyNotifiedException;
import com.example.bluemoon.exception.NoTargetHouseholdsException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.BillingPeriod;
import com.example.bluemoon.model.FeeCategory;
import com.example.bluemoon.model.enums.BillingCycle;
import com.example.bluemoon.model.enums.BillingPeriodStatus;
import com.example.bluemoon.model.enums.FeeKind;
import com.example.bluemoon.model.enums.NotificationType;
import com.example.bluemoon.repository.AppUserRepository;
import com.example.bluemoon.repository.BillingPeriodRepository;
import com.example.bluemoon.repository.FeeCategoryRepository;
import com.example.bluemoon.repository.NotificationBatchRepository;
import com.example.bluemoon.repository.ReceivableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Tự động lập kỳ thu định kỳ đầu tháng (chỉ gồm Phí quản lý chung cư và Phí dịch vụ chung cư)
 * và phát thông báo thu phí tới từng cư dân trong các hộ gia đình đang hoạt động.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MonthlyAutoBillingService {

    private static final String AUTO_NOTICE_MESSAGE =
            "Thông báo thu phí định kỳ đầu tháng (gồm Phí quản lý chung cư và Phí dịch vụ chung cư).";

    private final BillingPeriodRepository billingPeriodRepository;
    private final FeeCategoryRepository feeCategoryRepository;
    private final ReceivableRepository receivableRepository;
    private final NotificationBatchRepository notificationBatchRepository;
    private final AppUserRepository appUserRepository;
    private final NotificationService notificationService;
    private final ParkingBillingService parkingBillingService;
    private final Clock clock;

    public record AutoBillingResult(
            Long billingPeriodId,
            String periodCode,
            boolean periodCreated,
            int receivablesGenerated,
            boolean notificationsSent
    ) {
    }

    @Transactional
    public AutoBillingResult runForCurrentMonth() {
        YearMonth currentMonth = YearMonth.from(LocalDate.now(clock.withZone(TimeConfig.BUSINESS_ZONE)));
        return runForMonth(currentMonth);
    }

    @Transactional
    public AutoBillingResult runForMonth(YearMonth month) {
        AppUser actor = resolveSystemActor();
        if (actor == null) {
            log.warn("Bỏ qua lập kỳ thu tự động tháng {}: không tìm thấy tài khoản BQT/Kế toán đang hoạt động.", month);
            return new AutoBillingResult(null, null, false, 0, false);
        }

        String code = String.format("PERIOD-%04d%02d", month.getYear(), month.getMonthValue());
        String name = String.format("Kỳ thu phí tháng %02d/%04d", month.getMonthValue(), month.getYear());
        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.atEndOfMonth();

        Optional<BillingPeriod> existingPeriod = billingPeriodRepository.findByCode(code)
                .or(() -> billingPeriodRepository.findFirstByStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        endDate, startDate));

        boolean periodCreated = false;
        BillingPeriod period;
        if (existingPeriod.isPresent()) {
            period = existingPeriod.get();
        } else {
            BillingPeriod created = new BillingPeriod();
            created.setCode(code);
            created.setName(name);
            created.setStartDate(startDate);
            created.setEndDate(endDate);
            created.setStatus(BillingPeriodStatus.OPEN);
            period = billingPeriodRepository.saveAndFlush(created);
            periodCreated = true;
            log.info("Đã tự động tạo kỳ thu {} ({} - {}).", period.getCode(), startDate, endDate);
        }

        int receivablesGenerated = 0;
        if (period.getStatus() == BillingPeriodStatus.OPEN && period.getGeneratedAt() == null) {
            List<FeeCategory> targetFees = feeCategoryRepository.search(FeeKind.MANDATORY, true, "")
                    .stream()
                    .filter(f -> f.getBillingCycle() == BillingCycle.MONTHLY)
                    .filter(MonthlyAutoBillingService::isApartmentManagementOrServiceFee)
                    .toList();

            if (targetFees.isEmpty()) {
                log.warn("Không tìm thấy khoản thu Phí quản lý chung cư hoặc Phí dịch vụ chung cư đang hoạt động để lập kỳ {}.",
                        period.getCode());
                return new AutoBillingResult(period.getId(), period.getCode(), periodCreated, 0, false);
            }

            List<Long> feeCategoryIds = targetFees.stream().map(FeeCategory::getId).toList();
            receivablesGenerated = receivableRepository.generateReceivablesForFeeCategories(
                    period.getId(),
                    actor.getId(),
                    feeCategoryIds
            );

            if (receivablesGenerated > 0) {
                period.setGeneratedAt(Instant.now(clock));
                period.setGeneratedBy(actor);
                billingPeriodRepository.saveAndFlush(period);
                log.info("Đã tự động lập {} khoản phải thu (Phí quản lý & Phí dịch vụ chung cư) cho kỳ {}.",
                        receivablesGenerated, period.getCode());
                // US-28: lập phí gửi xe trước khi phát thông báo để số tiền trong thông báo đã gồm phí gửi xe.
                log.info("Phí gửi xe tự động kỳ {}: {}", period.getCode(),
                        parkingBillingService.generateLenient(period.getId(), actor));
            } else {
                log.warn("Không có khoản phải thu nào được lập cho kỳ {} (kiểm tra trạng thái hộ và diện tích căn hộ).",
                        period.getCode());
                return new AutoBillingResult(period.getId(), period.getCode(), periodCreated, 0, false);
            }
        }

        boolean notificationsSent = false;
        boolean alreadyNotified = notificationBatchRepository
                .findFirstByTypeAndBillingPeriod_IdOrderByIdAsc(NotificationType.FEE_NOTICE, period.getId())
                .isPresent();

        if (period.getGeneratedAt() != null && !alreadyNotified) {
            try {
                NotificationBatchResponse batch = notificationService.sendFeeNotices(
                        period.getId(),
                        new FeeNoticeRequest(AUTO_NOTICE_MESSAGE),
                        actor
                );
                notificationsSent = true;
                log.info("Đã tự động phát thông báo thu phí kỳ {} (batchId={}, đã gửi {}/{} hộ).",
                        period.getCode(), batch.batchId(), batch.sentCount(), batch.totalTargets());
            } catch (AlreadyNotifiedException | NoTargetHouseholdsException ex) {
                log.info("Không phát thông báo thu phí tự động cho kỳ {}: {}", period.getCode(), ex.getMessage());
            }
        }

        return new AutoBillingResult(
                period.getId(),
                period.getCode(),
                periodCreated,
                receivablesGenerated,
                notificationsSent
        );
    }

    /**
     * Chỉ chọn đúng 2 loại phí bắt buộc định kỳ theo yêu cầu:
     * Phí quản lý chung cư và Phí dịch vụ chung cư.
     */
    static boolean isApartmentManagementOrServiceFee(FeeCategory fee) {
        if (fee == null) {
            return false;
        }
        String normalizedName = normalize(fee.getName());
        if (normalizedName.contains("phi quan ly chung cu")
                || normalizedName.contains("phi dich vu chung cu")) {
            return true;
        }
        String code = fee.getCode() == null ? "" : fee.getCode().trim().toUpperCase(Locale.ROOT);
        return code.startsWith("FEE-QL") || code.startsWith("FEE-DV");
    }

    private AppUser resolveSystemActor() {
        List<AppUser> bqtUsers = appUserRepository.findActiveByRoleCode("BQT");
        if (!bqtUsers.isEmpty()) {
            return bqtUsers.get(0);
        }
        List<AppUser> accountants = appUserRepository.findActiveByRoleCode("ACCOUNTANT");
        return accountants.isEmpty() ? null : accountants.get(0);
    }

    private static String normalize(String text) {
        if (text == null) {
            return "";
        }
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD);
        return decomposed
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ")
                .trim();
    }
}
