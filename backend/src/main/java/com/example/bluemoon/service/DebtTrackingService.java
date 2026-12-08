package com.example.bluemoon.service;

import com.example.bluemoon.dto.HouseholdDebtDetailResponse;
import com.example.bluemoon.dto.HouseholdDebtItemResponse;
import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.dto.PeriodDebtSummaryResponse;
import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.exception.PeriodNotGeneratedException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.BillingPeriod;
import com.example.bluemoon.model.Household;
import com.example.bluemoon.model.Receivable;
import com.example.bluemoon.model.Resident;
import com.example.bluemoon.model.enums.PaymentStatus;
import com.example.bluemoon.repository.BillingPeriodRepository;
import com.example.bluemoon.repository.HouseholdRepository;
import com.example.bluemoon.repository.ReceivableRepository;
import com.example.bluemoon.repository.ResidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DebtTrackingService {

    private static final ZoneId VIETNAM_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final BillingPeriodRepository billingPeriodRepository;
    private final HouseholdRepository householdRepository;
    private final ReceivableRepository receivableRepository;
    private final ResidentRepository residentRepository;

    @Transactional(readOnly = true)
    public PageResponse<HouseholdDebtItemResponse> getHouseholdDebts(
            Long periodId,
            String statusFilter,
            String keyword,
            int page,
            int size
    ) {
        String normalizedStatus = normalizeStatusFilter(statusFilter);
        BillingPeriod period = billingPeriodRepository.findById(periodId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kỳ thu"));

        if (period.getGeneratedAt() == null) {
            throw new PeriodNotGeneratedException();
        }

        LocalDate today = LocalDate.now(VIETNAM_ZONE);
        List<Receivable> receivables = receivableRepository.findMandatoryByBillingPeriodId(periodId);
        List<HouseholdDebtItemResponse> aggregated = aggregateByHousehold(receivables, today);

        String kw = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        List<HouseholdDebtItemResponse> filtered = aggregated.stream()
                .filter(item -> matchesStatus(item, normalizedStatus))
                .filter(item -> kw.isEmpty()
                        || (item.householdCode() != null && item.householdCode().toLowerCase(Locale.ROOT).contains(kw))
                        || (item.apartmentNo() != null && item.apartmentNo().toLowerCase(Locale.ROOT).contains(kw))
                        || (item.headFullName() != null && item.headFullName().toLowerCase(Locale.ROOT).contains(kw)))
                .toList();

        int totalElements = filtered.size();
        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        int fromIndex = Math.min((page - 1) * size, totalElements);
        int toIndex = Math.min(fromIndex + size, totalElements);
        List<HouseholdDebtItemResponse> content = filtered.subList(fromIndex, toIndex);

        return new PageResponse<>(content, page, size, totalElements, totalPages);
    }

    @Transactional(readOnly = true)
    public PeriodDebtSummaryResponse getDebtSummary(Long periodId) {
        BillingPeriod period = billingPeriodRepository.findById(periodId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kỳ thu"));

        if (period.getGeneratedAt() == null) {
            throw new PeriodNotGeneratedException();
        }

        LocalDate today = LocalDate.now(VIETNAM_ZONE);
        List<Receivable> receivables = receivableRepository.findMandatoryByBillingPeriodId(periodId);
        List<HouseholdDebtItemResponse> aggregated = aggregateByHousehold(receivables, today);

        int totalHouseholds = aggregated.size();
        int paidCount = 0;
        int partialCount = 0;
        int unpaidCount = 0;
        int overdueCount = 0;
        BigDecimal totalDue = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;

        for (HouseholdDebtItemResponse item : aggregated) {
            totalDue = totalDue.add(item.totalDue());
            totalPaid = totalPaid.add(item.totalPaid());
            switch (item.status()) {
                case PAID -> paidCount++;
                case PARTIALLY_PAID -> partialCount++;
                case UNPAID -> unpaidCount++;
            }
            if (item.isOverdue()) {
                overdueCount++;
            }
        }

        BigDecimal totalOutstanding = totalDue.subtract(totalPaid).max(BigDecimal.ZERO);
        double completionRate = 0.0;
        if (totalDue.compareTo(BigDecimal.ZERO) > 0) {
            completionRate = totalPaid
                    .multiply(BigDecimal.valueOf(100))
                    .divide(totalDue, 1, RoundingMode.HALF_UP)
                    .doubleValue();
        }

        return new PeriodDebtSummaryResponse(
                period.getId(),
                period.getCode(),
                period.getName(),
                totalHouseholds,
                paidCount,
                partialCount,
                unpaidCount,
                overdueCount,
                totalDue,
                totalPaid,
                totalOutstanding,
                completionRate
        );
    }

    @Transactional(readOnly = true)
    public HouseholdDebtDetailResponse getHouseholdDebtDetails(
            Long householdId,
            Long billingPeriodId,
            String statusFilter
    ) {
        String normalizedStatus = normalizeStatusFilter(statusFilter);
        Household household = householdRepository.findByIdAndDeletedAtIsNull(householdId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hộ gia đình"));

        String headFullName = residentRepository.findByHouseholdIdAndHeadTrueAndDeletedAtIsNull(householdId)
                .map(Resident::getFullName)
                .orElse(null);

        LocalDate today = LocalDate.now(VIETNAM_ZONE);
        List<Receivable> receivables = receivableRepository.findMandatoryByHouseholdId(householdId, billingPeriodId);

        List<HouseholdDebtDetailResponse.Item> items = receivables.stream()
                .map(r -> toDetailItem(r, today))
                .filter(item -> matchesItemStatus(item.status(), item.isOverdue(), normalizedStatus))
                .toList();

        BigDecimal totalOutstanding = items.stream()
                .map(HouseholdDebtDetailResponse.Item::outstandingAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new HouseholdDebtDetailResponse(
                household.getId(),
                household.getHouseholdCode(),
                household.getApartmentNo(),
                headFullName,
                totalOutstanding,
                items
        );
    }

    private List<HouseholdDebtItemResponse> aggregateByHousehold(List<Receivable> receivables, LocalDate today) {
        Map<Long, List<Receivable>> byHousehold = new LinkedHashMap<>();
        for (Receivable r : receivables) {
            byHousehold.computeIfAbsent(r.getHousehold().getId(), k -> new ArrayList<>()).add(r);
        }

        List<HouseholdDebtItemResponse> result = new ArrayList<>();
        for (Map.Entry<Long, List<Receivable>> entry : byHousehold.entrySet()) {
            Long householdId = entry.getKey();
            List<Receivable> list = entry.getValue();
            Household h = list.get(0).getHousehold();

            Resident head = residentRepository.findByHouseholdIdAndHeadTrueAndDeletedAtIsNull(householdId).orElse(null);
            String headFullName = head != null ? head.getFullName() : null;
            String phone = head != null ? head.getPhone() : null;

            BigDecimal totalDue = BigDecimal.ZERO;
            BigDecimal totalPaid = BigDecimal.ZERO;
            LocalDate earliestUnpaidDue = null;
            LocalDate earliestAnyDue = null;
            boolean isOverdue = false;

            for (Receivable r : list) {
                BigDecimal due = r.getAmountDue();
                BigDecimal paid = r.getPaidAmount() != null ? r.getPaidAmount() : BigDecimal.ZERO;
                BigDecimal outstanding = due.subtract(paid).max(BigDecimal.ZERO);

                totalDue = totalDue.add(due);
                totalPaid = totalPaid.add(paid);

                if (earliestAnyDue == null || r.getDueDate().isBefore(earliestAnyDue)) {
                    earliestAnyDue = r.getDueDate();
                }
                if (outstanding.compareTo(BigDecimal.ZERO) > 0) {
                    if (earliestUnpaidDue == null || r.getDueDate().isBefore(earliestUnpaidDue)) {
                        earliestUnpaidDue = r.getDueDate();
                    }
                    if (r.getDueDate().isBefore(today)) {
                        isOverdue = true;
                    }
                }
            }

            BigDecimal outstandingTotal = totalDue.subtract(totalPaid).max(BigDecimal.ZERO);
            PaymentStatus status;
            if (outstandingTotal.compareTo(BigDecimal.ZERO) <= 0) {
                status = PaymentStatus.PAID;
            } else if (totalPaid.compareTo(BigDecimal.ZERO) > 0) {
                status = PaymentStatus.PARTIALLY_PAID;
            } else {
                status = PaymentStatus.UNPAID;
            }

            result.add(new HouseholdDebtItemResponse(
                    h.getId(),
                    h.getHouseholdCode(),
                    h.getApartmentNo(),
                    headFullName,
                    phone,
                    totalDue,
                    totalPaid,
                    outstandingTotal,
                    status,
                    list.size(),
                    earliestUnpaidDue != null ? earliestUnpaidDue : earliestAnyDue,
                    isOverdue
            ));
        }
        return result;
    }

    private HouseholdDebtDetailResponse.Item toDetailItem(Receivable r, LocalDate today) {
        BigDecimal paid = r.getPaidAmount() != null ? r.getPaidAmount() : BigDecimal.ZERO;
        BigDecimal outstanding = r.getAmountDue().subtract(paid).max(BigDecimal.ZERO);
        PaymentStatus status = computeStatus(r.getAmountDue(), paid);
        boolean isOverdue = outstanding.compareTo(BigDecimal.ZERO) > 0 && r.getDueDate().isBefore(today);

        return new HouseholdDebtDetailResponse.Item(
                r.getId(),
                r.getBillingPeriod().getCode(),
                r.getBillingPeriod().getName(),
                r.getFeeCategory().getName(),
                r.getAmountDue(),
                paid,
                outstanding,
                r.getDueDate(),
                status,
                isOverdue,
                r.getVersion()
        );
    }

    private PaymentStatus computeStatus(BigDecimal amountDue, BigDecimal paidAmount) {
        if (paidAmount.compareTo(amountDue) >= 0) {
            return PaymentStatus.PAID;
        }
        if (paidAmount.compareTo(BigDecimal.ZERO) > 0) {
            return PaymentStatus.PARTIALLY_PAID;
        }
        return PaymentStatus.UNPAID;
    }

    private String normalizeStatusFilter(String status) {
        if (status == null || status.isBlank()) {
            return "ALL";
        }
        String upper = status.trim().toUpperCase(Locale.ROOT);
        if (!Set.of("ALL", "PAID", "PARTIALLY_PAID", "UNPAID", "OVERDUE").contains(upper)) {
            throw new AppValidationException(
                    "Trạng thái lọc không hợp lệ",
                    Map.of("status", "Trạng thái phải là ALL, PAID, PARTIALLY_PAID, UNPAID hoặc OVERDUE")
            );
        }
        return upper;
    }

    private boolean matchesStatus(HouseholdDebtItemResponse item, String statusFilter) {
        return matchesItemStatus(item.status(), item.isOverdue(), statusFilter);
    }

    private boolean matchesItemStatus(PaymentStatus status, boolean isOverdue, String statusFilter) {
        return switch (statusFilter) {
            case "ALL" -> true;
            case "PAID" -> status == PaymentStatus.PAID;
            case "PARTIALLY_PAID" -> status == PaymentStatus.PARTIALLY_PAID;
            case "UNPAID" -> status == PaymentStatus.UNPAID;
            case "OVERDUE" -> isOverdue;
            default -> true;
        };
    }
}
