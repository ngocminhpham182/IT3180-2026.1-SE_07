package com.example.bluemoon.service;


import com.example.bluemoon.dto.BillingGenerationResponse;
import com.example.bluemoon.dto.FeeGenerationAggregate;
import com.example.bluemoon.dto.FeeGenerationSummary;
import com.example.bluemoon.dto.ManualFeeAggregate;
import com.example.bluemoon.dto.SkippedReceivable;
import com.example.bluemoon.exception.*;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.BillingPeriod;
import com.example.bluemoon.model.enums.BillingPeriodStatus;
import com.example.bluemoon.repository.BillingPeriodRepository;
import com.example.bluemoon.repository.ReceivableRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BillingGenerationService {

    private final BillingPeriodRepository billingPeriodRepository;
    private final ReceivableRepository receivableRepository;
    private final ParkingBillingService parkingBillingService;

    @Transactional
    public BillingGenerationResponse generate(
            Long billingPeriodId,
            boolean dryRun,
            AppUser currentUser
    ) {
        // 1. Khóa kỳ thu
        BillingPeriod period = billingPeriodRepository
                .findByIdForUpdate(billingPeriodId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Không tìm thấy kỳ thu"));

        // 2. Kiểm tra kỳ đã đóng chưa
        if (period.getStatus() == BillingPeriodStatus.CLOSED) {
            throw new BillingPeriodClosedException();
        }

        // 3. Kiểm tra kỳ đã được lập chưa
        if (period.getGeneratedAt() != null) {
            throw new BillingPeriodAlreadyGeneratedException(
                    period.getGeneratedAt()
            );
        }

        // 4. Khóa các khoản mandatory active
        // Giúp tuần tự hóa việc xét ONE_TIME giữa các kỳ khác nhau.
        receivableRepository.lockActiveMandatoryFeeCategories();

        // 5. Kiểm tra có khoản thu đủ điều kiện
        if (receivableRepository.countEligibleFees() == 0) {
            throw new NoActiveFeeException();
        }

        // 6. Lấy thống kê trước khi INSERT
        List<FeeGenerationAggregate> aggregates =
                receivableRepository.getGenerationAggregates();

        List<SkippedReceivable> skipped =
                receivableRepository.getSkippedReceivables()
                        .stream()
                        .map(item -> new SkippedReceivable(
                                item.getHouseholdId(),
                                item.getHouseholdCode(),
                                item.getApartmentNo(),
                                item.getFeeCategoryId(),
                                item.getFeeCode(),
                                "MISSING_AREA"
                        ))
                        .toList();

        long generatedCount = aggregates.stream()
                .mapToLong(FeeGenerationAggregate::getReceivableCount)
                .sum();

        // 7. Không có receivable nào có thể sinh
        if (generatedCount == 0) {
            throw new NothingToGenerateException(skipped);
        }

        Set<Long> householdIds = new HashSet<>(
                receivableRepository.findHouseholdIdsToGenerate());

        long inactiveHouseholdCount =
                receivableRepository.countInactiveHouseholds();

        // 8. Dry run: chỉ tính thử phí gửi xe, không ghi dữ liệu.
        //    Generate thật: INSERT hàng loạt rồi lập phí gửi xe cho các hộ có xe ACTIVE.
        ParkingBillingService.Preview parking = null;
        if (dryRun) {
            parking = parkingBillingService.preview(period.getId(), currentUser);
            householdIds.addAll(parking.householdIds());
        } else {
            int insertedCount = receivableRepository.generateReceivables(
                    period.getId(),
                    currentUser.getId()
            );

            // Đảm bảo số lượng INSERT khớp với số đã tính
            if (insertedCount != generatedCount) {
                throw new IllegalStateException(
                        "Số receivable được lập không khớp với kết quả tính toán"
                );
            }

            period.setGeneratedAt(Instant.now());
            period.setGeneratedBy(currentUser);

            billingPeriodRepository.save(period);
            parkingBillingService.generateLenient(period.getId(), currentUser);
        }
        householdIds.addAll(
                receivableRepository.findHouseholdIdsByBillingPeriodId(period.getId()));

        // 9. Tổng hợp mọi khoản thu của kỳ: khoản tự tính, phí gửi xe và khoản thu hộ (điện, nước, internet)
        List<FeeGenerationSummary> byFee = new ArrayList<>();
        for (FeeGenerationAggregate item : aggregates) {
            byFee.add(new FeeGenerationSummary(
                    item.getFeeCategoryId(),
                    item.getFeeCode(),
                    item.getFeeName(),
                    item.getReceivableCount(),
                    item.getTotalAmount(),
                    false
            ));
        }
        for (ManualFeeAggregate item : receivableRepository.getManualFeeAggregates(period.getId())) {
            long count = item.getReceivableCount();
            BigDecimal amount = item.getTotalAmount();
            if (parking != null) {
                count += parking.count(item.getFeeCategoryId());
                amount = amount.add(parking.amount(item.getFeeCategoryId()));
            }
            byFee.add(new FeeGenerationSummary(
                    item.getFeeCategoryId(),
                    item.getFeeCode(),
                    item.getFeeName(),
                    count,
                    amount,
                    Boolean.TRUE.equals(item.getInputRequired())
            ));
        }

        return new BillingGenerationResponse(
                period.getId(),
                dryRun,
                byFee.stream().mapToLong(FeeGenerationSummary::receivableCount).sum(),
                householdIds.size(),
                byFee.stream()
                        .map(FeeGenerationSummary::totalAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add),
                byFee,
                skipped,
                inactiveHouseholdCount
        );
    }
}
