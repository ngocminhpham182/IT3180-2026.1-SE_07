package com.example.bluemoon.service;

import com.example.bluemoon.dto.*;
import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.exception.ResidentLinkRequiredException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.*;
import com.example.bluemoon.model.enums.PaymentStatus;
import com.example.bluemoon.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MeFinanceService {

    private static final ZoneId VIETNAM_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final ResidentRepository residentRepository;
    private final ReceivableRepository receivableRepository;
    private final BillingPeriodRepository billingPeriodRepository;
    private final PaymentReceiptRepository paymentReceiptRepository;
    private final PaymentReceiptDetailRepository paymentReceiptDetailRepository;

    @Transactional(readOnly = true)
    public PageResponse<MyReceivableItemResponse> getMyReceivables(
            AppUser currentUser,
            String statusFilter,
            Long billingPeriodId,
            int page,
            int size
    ) {
        Household household = resolveLinkedHousehold(currentUser);
        String normalizedStatus = normalizeStatusFilter(statusFilter);
        LocalDate today = LocalDate.now(VIETNAM_ZONE);

        List<Receivable> receivables = receivableRepository.findMandatoryByHouseholdId(
                household.getId(),
                billingPeriodId
        );

        List<MyReceivableItemResponse> filtered = receivables.stream()
                .sorted(Comparator
                        .comparing((Receivable r) -> r.getBillingPeriod().getStartDate()).reversed()
                        .thenComparing(Receivable::getDueDate)
                        .thenComparing(Receivable::getId))
                .map(r -> toMyReceivableItem(r, today))
                .filter(item -> matchesFilter(item.status(), item.isOverdue(), normalizedStatus))
                .toList();

        int totalElements = filtered.size();
        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        int fromIndex = Math.min((page - 1) * size, totalElements);
        int toIndex = Math.min(fromIndex + size, totalElements);
        List<MyReceivableItemResponse> content = filtered.subList(fromIndex, toIndex);

        return new PageResponse<>(content, page, size, totalElements, totalPages);
    }

    @Transactional(readOnly = true)
    public MyReceivableSummaryResponse getMyReceivablesSummary(AppUser currentUser) {
        Household household = resolveLinkedHousehold(currentUser);
        LocalDate today = LocalDate.now(VIETNAM_ZONE);

        List<Receivable> allMandatory = receivableRepository.findMandatoryByHouseholdId(household.getId(), null);

        Long currentPeriodId = billingPeriodRepository
                .findFirstByGeneratedAtIsNotNullOrderByStartDateDescIdDesc()
                .map(BillingPeriod::getId)
                .orElse(null);

        BigDecimal totalCurrentPeriodDue = BigDecimal.ZERO;
        BigDecimal totalCurrentPeriodPaid = BigDecimal.ZERO;
        BigDecimal totalOverdueDebt = BigDecimal.ZERO;
        BigDecimal totalPayableAmount = BigDecimal.ZERO;

        for (Receivable r : allMandatory) {
            BigDecimal due = r.getAmountDue();
            BigDecimal paid = r.getPaidAmount() != null ? r.getPaidAmount() : BigDecimal.ZERO;
            BigDecimal outstanding = due.subtract(paid).max(BigDecimal.ZERO);

            if (currentPeriodId != null && currentPeriodId.equals(r.getBillingPeriod().getId())) {
                totalCurrentPeriodDue = totalCurrentPeriodDue.add(due);
                totalCurrentPeriodPaid = totalCurrentPeriodPaid.add(paid);
            }

            if (outstanding.compareTo(BigDecimal.ZERO) > 0) {
                totalPayableAmount = totalPayableAmount.add(outstanding);
                if (r.getDueDate().isBefore(today)) {
                    totalOverdueDebt = totalOverdueDebt.add(outstanding);
                }
            }
        }

        BigDecimal currentPeriodOutstanding = totalCurrentPeriodDue.subtract(totalCurrentPeriodPaid).max(BigDecimal.ZERO);

        return new MyReceivableSummaryResponse(
                household.getHouseholdCode(),
                household.getApartmentNo(),
                totalCurrentPeriodDue,
                totalCurrentPeriodPaid,
                currentPeriodOutstanding,
                totalOverdueDebt,
                totalPayableAmount
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<MyPaymentItemResponse> getMyPayments(
            AppUser currentUser,
            Integer year,
            int page,
            int size
    ) {
        Household household = resolveLinkedHousehold(currentUser);
        PageRequest pageable = PageRequest.of(page - 1, size);

        Page<PaymentReceipt> receiptPage = paymentReceiptRepository.findByHouseholdIdAndYear(
                household.getId(),
                year,
                pageable
        );

        List<Long> receiptIds = receiptPage.getContent().stream()
                .map(PaymentReceipt::getId)
                .toList();

        Map<Long, List<MyPaymentItemResponse.DetailItem>> detailsByReceiptId = new HashMap<>();
        if (!receiptIds.isEmpty()) {
            List<PaymentReceiptDetail> details = paymentReceiptDetailRepository.findByReceipt_IdIn(receiptIds);
            for (PaymentReceiptDetail d : details) {
                detailsByReceiptId
                        .computeIfAbsent(d.getReceipt().getId(), k -> new ArrayList<>())
                        .add(new MyPaymentItemResponse.DetailItem(
                                d.getReceivable().getFeeCategory().getName(),
                                d.getAmountPaid()
                        ));
            }
        }

        List<MyPaymentItemResponse> content = receiptPage.getContent().stream()
                .map(r -> new MyPaymentItemResponse(
                        r.getId(),
                        r.getReceiptCode(),
                        r.getPaymentDate(),
                        r.getTotalAmount(),
                        r.getPaymentMethod(),
                        r.getNote(),
                        r.getCreatedBy() != null ? r.getCreatedBy().getFullName() : null,
                        detailsByReceiptId.getOrDefault(r.getId(), List.of())
                ))
                .toList();

        return new PageResponse<>(
                content,
                receiptPage.getNumber() + 1,
                receiptPage.getSize(),
                receiptPage.getTotalElements(),
                receiptPage.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public PaymentReceiptDetailResponse getMyPaymentById(AppUser currentUser, Long receiptId) {
        Household household = resolveLinkedHousehold(currentUser);

        Optional<PaymentReceipt> owned = paymentReceiptRepository.findByIdAndHouseholdIdWithDetails(
                receiptId,
                household.getId()
        );
        if (owned.isEmpty()) {
            if (paymentReceiptRepository.existsById(receiptId)) {
                throw new AccessDeniedException("Bạn không có quyền xem phiếu thu của hộ khác");
            }
            throw new ResourceNotFoundException("Không tìm thấy phiếu thu");
        }

        PaymentReceipt receipt = owned.get();
        String headFullName = residentRepository.findByHouseholdIdAndHeadTrueAndDeletedAtIsNull(household.getId())
                .map(Resident::getFullName)
                .orElse(null);

        List<PaymentReceiptDetailResponse.DetailItem> details = receipt.getDetails().stream()
                .sorted(Comparator.comparing(PaymentReceiptDetail::getId))
                .map(d -> new PaymentReceiptDetailResponse.DetailItem(
                        d.getReceivable().getId(),
                        d.getReceivable().getFeeCategory().getName(),
                        d.getReceivable().getBillingPeriod().getName(),
                        d.getAmountPaid()
                ))
                .toList();

        return new PaymentReceiptDetailResponse(
                receipt.getId(),
                receipt.getReceiptCode(),
                new PaymentReceiptDetailResponse.HouseholdSummary(
                        household.getId(),
                        household.getHouseholdCode(),
                        household.getApartmentNo(),
                        headFullName
                ),
                receipt.getTotalAmount(),
                receipt.getPaymentMethod(),
                receipt.getPaymentDate(),
                receipt.getNote(),
                receipt.getCreatedBy() != null ? receipt.getCreatedBy().getFullName() : null,
                receipt.getCreatedAt(),
                details
        );
    }

    public Household resolveLinkedHousehold(AppUser currentUser) {
        if (currentUser == null || currentUser.getResidentId() == null) {
            throw new ResidentLinkRequiredException();
        }
        Resident resident = residentRepository.findByIdAndDeletedAtIsNull(currentUser.getResidentId())
                .orElseThrow(ResidentLinkRequiredException::new);
        Household household = resident.getHousehold();
        if (household == null || household.getDeletedAt() != null) {
            throw new ResidentLinkRequiredException();
        }
        return household;
    }

    private MyReceivableItemResponse toMyReceivableItem(Receivable r, LocalDate today) {
        BigDecimal paid = r.getPaidAmount() != null ? r.getPaidAmount() : BigDecimal.ZERO;
        BigDecimal outstanding = r.getAmountDue().subtract(paid).max(BigDecimal.ZERO);
        PaymentStatus status;
        if (paid.compareTo(r.getAmountDue()) >= 0) {
            status = PaymentStatus.PAID;
        } else if (paid.compareTo(BigDecimal.ZERO) > 0) {
            status = PaymentStatus.PARTIALLY_PAID;
        } else {
            status = PaymentStatus.UNPAID;
        }
        boolean isOverdue = outstanding.compareTo(BigDecimal.ZERO) > 0 && r.getDueDate().isBefore(today);

        return new MyReceivableItemResponse(
                r.getId(),
                r.getBillingPeriod().getId(),
                r.getBillingPeriod().getName(),
                r.getFeeCategory().getName(),
                r.getFeeCategory().getFeeKind(),
                r.getFeeCategory().getCalculationMethod(),
                r.getQuantity(),
                r.getUnitPriceApplied(),
                r.getAmountDue(),
                paid,
                outstanding,
                r.getDueDate(),
                status,
                isOverdue
        );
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

    private boolean matchesFilter(PaymentStatus status, boolean isOverdue, String filter) {
        return switch (filter) {
            case "ALL" -> true;
            case "PAID" -> status == PaymentStatus.PAID;
            case "PARTIALLY_PAID" -> status == PaymentStatus.PARTIALLY_PAID;
            case "UNPAID" -> status == PaymentStatus.UNPAID;
            case "OVERDUE" -> isOverdue;
            default -> true;
        };
    }
}
