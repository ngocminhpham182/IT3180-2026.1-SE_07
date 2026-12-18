package com.example.bluemoon.service;

import com.example.bluemoon.dto.BankPaymentConfigResponse;
import com.example.bluemoon.dto.HouseholdDue;
import com.example.bluemoon.dto.PaymentInfoResponse;
import com.example.bluemoon.dto.UpdateBankPaymentConfigRequest;
import com.example.bluemoon.exception.ForbiddenException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.BankPaymentConfig;
import com.example.bluemoon.model.BillingPeriod;
import com.example.bluemoon.model.Household;
import com.example.bluemoon.model.enums.BillingPeriodStatus;
import com.example.bluemoon.repository.BankPaymentConfigRepository;
import com.example.bluemoon.repository.BillingPeriodRepository;
import com.example.bluemoon.repository.ReceivableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** US-21: tài khoản ngân hàng, mã QR tĩnh và cú pháp chuyển khoản. */
@Service
@RequiredArgsConstructor
public class PaymentInfoService {

    static final String ALL_PAID_MESSAGE =
            "Căn hộ đã hoàn thành đóng phí kỳ này, không còn khoản nợ cần thanh toán";
    static final String KEEP_SYNTAX_NOTE =
            "Vui lòng giữ nguyên cú pháp chuyển khoản để Ban quản trị đối soát chính xác.";

    private final BankPaymentConfigRepository bankPaymentConfigRepository;
    private final BillingPeriodRepository billingPeriodRepository;
    private final ReceivableRepository receivableRepository;
    private final HouseholdDueService householdDueService;
    private final CurrentHouseholdResolver currentHouseholdResolver;

    @Transactional(readOnly = true)
    public PaymentInfoResponse getMyPaymentInfo(
            AppUser currentUser,
            Long billingPeriodId,
            Long requestedHouseholdId
    ) {
        // AC3: hộ luôn được xác định từ tài khoản đăng nhập, không lấy từ tham số.
        Household household = currentHouseholdResolver.resolve(currentUser);

        if (requestedHouseholdId != null
                && !requestedHouseholdId.equals(household.getId())) {
            throw new ForbiddenException(
                    "Bạn không có quyền xem thông tin thanh toán của hộ gia đình khác"
            );
        }

        BillingPeriod period = resolvePeriod(billingPeriodId, household);

        if (period == null) {
            // Hộ chưa phát sinh khoản bắt buộc ở bất kỳ kỳ nào.
            return allPaid(household, null);
        }

        HouseholdDue due = householdDueService.getHouseholdDue(period.getId(), household);

        if (!due.hasOutstanding()) {
            return allPaid(household, period);
        }

        BankPaymentConfig config = bankPaymentConfigRepository
                .findFirstByActiveTrueOrderByIdDesc()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ban quản trị chưa cấu hình tài khoản ngân hàng nhận chuyển khoản"
                ));

        return new PaymentInfoResponse(
                household.getId(),
                household.getHouseholdCode(),
                household.getApartmentNo(),
                period.getId(),
                period.getCode(),
                period.getName(),
                false,
                due.outstandingAmount(),
                new PaymentInfoResponse.BankInfo(
                        config.getBankCode(),
                        config.getBankName(),
                        config.getAccountNumber(),
                        config.getAccountHolder(),
                        config.getQrImageUrl()
                ),
                buildTransferSyntax(config.getSyntaxTemplate(), household, period),
                KEEP_SYNTAX_NOTE
        );
    }

    @Transactional(readOnly = true)
    public BankPaymentConfigResponse getBankTransferConfig() {
        return bankPaymentConfigRepository
                .findFirstByActiveTrueOrderByIdDesc()
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Chưa cấu hình tài khoản ngân hàng nhận chuyển khoản"
                ));
    }

    @Transactional
    public BankPaymentConfigResponse updateBankTransferConfig(
            UpdateBankPaymentConfigRequest request,
            AppUser currentUser
    ) {
        BankPaymentConfig config = bankPaymentConfigRepository
                .findFirstByActiveTrueOrderByIdDesc()
                .orElseGet(BankPaymentConfig::new);

        config.setBankCode(request.bankCode().trim().toUpperCase());
        config.setBankName(request.bankName().trim());
        config.setAccountNumber(request.accountNumber().trim());
        config.setAccountHolder(request.accountHolder().trim());
        config.setQrImageUrl(request.qrImageUrl().trim());
        config.setActive(true);
        config.setUpdatedBy(currentUser);

        return toResponse(bankPaymentConfigRepository.saveAndFlush(config));
    }

    /** AC4: cú pháp chuẩn hóa "[Mã căn hộ] [Kỳ thu]", ví dụ "A101 KY_2026_11". */
    static String buildTransferSyntax(
            String template,
            Household household,
            BillingPeriod period
    ) {
        String pattern = template == null || template.isBlank()
                ? BankPaymentConfig.DEFAULT_SYNTAX_TEMPLATE
                : template;

        return pattern
                .replace("{APARTMENT_NO}", household.getApartmentNo())
                .replace("{HOUSEHOLD_CODE}", household.getHouseholdCode())
                .replace("{PERIOD_CODE}", period.getCode())
                .trim()
                .replaceAll("\\s+", " ");
    }

    private BillingPeriod resolvePeriod(Long billingPeriodId, Household household) {
        if (billingPeriodId != null) {
            return billingPeriodRepository
                    .findById(billingPeriodId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kỳ thu"));
        }

        // Mặc định: kỳ đang mở gần nhất mà hộ có khoản phải thu, nếu không có thì kỳ gần nhất.
        List<BillingPeriod> periods =
                receivableRepository.findBillingPeriodsOfHousehold(household.getId());

        return periods.stream()
                .filter(p -> p.getStatus() == BillingPeriodStatus.OPEN)
                .findFirst()
                .orElseGet(() -> periods.isEmpty() ? null : periods.get(0));
    }

    private PaymentInfoResponse allPaid(Household household, BillingPeriod period) {
        return new PaymentInfoResponse(
                household.getId(),
                household.getHouseholdCode(),
                household.getApartmentNo(),
                period != null ? period.getId() : null,
                period != null ? period.getCode() : null,
                period != null ? period.getName() : null,
                true,
                BigDecimal.ZERO,
                null,
                null,
                ALL_PAID_MESSAGE + "."
        );
    }

    private BankPaymentConfigResponse toResponse(BankPaymentConfig config) {
        return new BankPaymentConfigResponse(
                config.getId(),
                config.getBankCode(),
                config.getBankName(),
                config.getAccountNumber(),
                config.getAccountHolder(),
                config.getQrImageUrl(),
                config.getSyntaxTemplate(),
                config.getUpdatedAt(),
                config.getUpdatedBy() != null ? config.getUpdatedBy().getFullName() : null
        );
    }
}
