package com.example.bluemoon.service;

import com.example.bluemoon.dto.*;
import com.example.bluemoon.exception.*;
import com.example.bluemoon.model.*;
import com.example.bluemoon.model.enums.BillingPeriodStatus;
import com.example.bluemoon.model.enums.PaymentMethod;
import com.example.bluemoon.model.enums.PaymentStatus;
import com.example.bluemoon.repository.HouseholdRepository;
import com.example.bluemoon.repository.PaymentReceiptRepository;
import com.example.bluemoon.repository.ReceivableRepository;
import com.example.bluemoon.repository.ResidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final ZoneId VIETNAM_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter RECEIPT_MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyyMM");

    private final HouseholdRepository householdRepository;
    private final ReceivableRepository receivableRepository;
    private final PaymentReceiptRepository paymentReceiptRepository;
    private final ResidentRepository residentRepository;

    @Transactional
    public CashPaymentResponse payCash(CashPaymentRequest request, AppUser currentUser) {
        LocalDate today = LocalDate.now(VIETNAM_ZONE);
        if (request.paymentDate().isAfter(today)) {
            throw new AppValidationException(
                    "Ngày thu tiền không được ở tương lai",
                    Map.of("paymentDate", "Ngày thu tiền không được lớn hơn ngày hiện tại")
            );
        }

        // Check duplicate receivableIds
        Set<Long> seenIds = new HashSet<>();
        for (CashPaymentRequest.Item item : request.items()) {
            if (!seenIds.add(item.receivableId())) {
                throw new AppValidationException(
                        "Danh sách khoản thu chứa khoản phải thu bị trùng lặp",
                        Map.of("items", "Khoản phải thu #" + item.receivableId() + " bị trùng lặp")
                );
            }
        }

        Household household = householdRepository.findByIdAndDeletedAtIsNull(request.householdId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hộ gia đình"));

        if (!"ACTIVE".equalsIgnoreCase(household.getStatus())) {
            throw new HouseholdInactiveException();
        }

        // Lock in ascending receivableId order to prevent deadlocks
        List<CashPaymentRequest.Item> sortedItems = request.items().stream()
                .sorted(Comparator.comparing(CashPaymentRequest.Item::receivableId))
                .toList();

        Map<Long, Receivable> updatedReceivables = new HashMap<>();
        Map<Long, BigDecimal> paidAmountsByReceivable = new HashMap<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CashPaymentRequest.Item item : sortedItems) {
            Receivable receivable = receivableRepository.findByIdForUpdate(item.receivableId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khoản phải thu #" + item.receivableId()));

            if (!receivable.getHousehold().getId().equals(household.getId())) {
                throw new AppValidationException(
                        "Khoản phải thu không thuộc hộ gia đình đã chọn",
                        Map.of("items", "Khoản phải thu #" + item.receivableId() + " không thuộc hộ " + household.getHouseholdCode())
                );
            }

            if (receivable.getBillingPeriod().getStatus() == BillingPeriodStatus.CLOSED) {
                throw new BillingPeriodClosedException();
            }

            if (!Objects.equals(receivable.getVersion(), item.expectedVersion())) {
                throw new VersionConflictException(
                        receivable.getId(),
                        receivable.getVersion(),
                        item.expectedVersion()
                );
            }

            BigDecimal currentPaid = receivable.getPaidAmount() != null ? receivable.getPaidAmount() : BigDecimal.ZERO;
            BigDecimal outstanding = receivable.getAmountDue().subtract(currentPaid);

            if (outstanding.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ReceivableAlreadyPaidException(receivable.getId(), currentPaid);
            }

            BigDecimal payAmount = item.amount().setScale(0, RoundingMode.HALF_UP);
            if (payAmount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new AppValidationException(
                        "Số tiền thu phải lớn hơn 0",
                        Map.of("items", "Số tiền thu phải lớn hơn 0")
                );
            }

            if (payAmount.compareTo(outstanding) > 0) {
                throw new InvalidPaymentAmountException(outstanding, payAmount);
            }

            BigDecimal newPaid = currentPaid.add(payAmount);
            receivable.setPaidAmount(newPaid);
            if (newPaid.compareTo(receivable.getAmountDue()) >= 0) {
                receivable.setPaymentStatus(PaymentStatus.PAID);
            } else {
                receivable.setPaymentStatus(PaymentStatus.PARTIALLY_PAID);
            }

            Receivable saved = receivableRepository.saveAndFlush(receivable);
            updatedReceivables.put(saved.getId(), saved);
            paidAmountsByReceivable.put(saved.getId(), payAmount);
            totalAmount = totalAmount.add(payAmount);
        }

        String receiptCode = generateReceiptCode(request.paymentDate());
        String note = request.note() != null && !request.note().isBlank() ? request.note().trim() : null;

        PaymentReceipt receipt = PaymentReceipt.builder()
                .receiptCode(receiptCode)
                .household(household)
                .totalAmount(totalAmount)
                .paymentMethod(PaymentMethod.CASH)
                .paymentDate(request.paymentDate())
                .note(note)
                .createdBy(currentUser)
                .build();

        for (CashPaymentRequest.Item item : request.items()) {
            Receivable r = updatedReceivables.get(item.receivableId());
            BigDecimal payAmount = paidAmountsByReceivable.get(item.receivableId());
            PaymentReceiptDetail detail = PaymentReceiptDetail.builder()
                    .receipt(receipt)
                    .receivable(r)
                    .amountPaid(payAmount)
                    .build();
            receipt.getDetails().add(detail);
        }

        PaymentReceipt savedReceipt = paymentReceiptRepository.save(receipt);

        List<CashPaymentResponse.ItemResult> itemResults = request.items().stream()
                .map(item -> {
                    Receivable r = updatedReceivables.get(item.receivableId());
                    BigDecimal paid = r.getPaidAmount() != null ? r.getPaidAmount() : BigDecimal.ZERO;
                    BigDecimal outstanding = r.getAmountDue().subtract(paid).max(BigDecimal.ZERO);
                    return new CashPaymentResponse.ItemResult(
                            r.getId(),
                            r.getFeeCategory().getName(),
                            r.getAmountDue(),
                            paid,
                            outstanding,
                            r.getPaymentStatus(),
                            r.getVersion()
                    );
                })
                .toList();

        return new CashPaymentResponse(
                savedReceipt.getId(),
                savedReceipt.getReceiptCode(),
                household.getId(),
                household.getHouseholdCode(),
                household.getApartmentNo(),
                savedReceipt.getTotalAmount(),
                savedReceipt.getPaymentDate(),
                savedReceipt.getPaymentMethod(),
                new CashPaymentResponse.RecordedBy(currentUser.getId(), currentUser.getFullName()),
                savedReceipt.getCreatedAt(),
                itemResults
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<PaymentReceiptListItemResponse> getReceipts(
            String keyword,
            LocalDate fromDate,
            LocalDate toDate,
            int page,
            int size
    ) {
        String cleanKeyword = keyword == null ? "" : keyword.trim();
        PageRequest pageable = PageRequest.of(page - 1, size);

        Page<PaymentReceipt> receiptPage = paymentReceiptRepository.searchReceipts(
                cleanKeyword,
                fromDate,
                toDate,
                pageable
        );

        Map<Long, String> headNameCache = new HashMap<>();
        List<PaymentReceiptListItemResponse> content = receiptPage.getContent().stream()
                .map(r -> {
                    Household h = r.getHousehold();
                    String headFullName = headNameCache.computeIfAbsent(h.getId(), hid ->
                            residentRepository.findByHouseholdIdAndHeadTrueAndDeletedAtIsNull(hid)
                                    .map(Resident::getFullName)
                                    .orElse(null)
                    );
                    String collectorName = r.getCreatedBy() != null ? r.getCreatedBy().getFullName() : null;
                    return new PaymentReceiptListItemResponse(
                            r.getId(),
                            r.getId(),
                            r.getReceiptCode(),
                            new PaymentReceiptListItemResponse.HouseholdSummary(
                                    h.getId(),
                                    h.getHouseholdCode(),
                                    h.getApartmentNo(),
                                    headFullName
                            ),
                            r.getTotalAmount(),
                            r.getPaymentMethod(),
                            r.getPaymentDate(),
                            r.getNote(),
                            collectorName,
                            collectorName,
                            r.getCreatedAt()
                    );
                })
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
    public PaymentReceiptDetailResponse getReceiptById(Long id) {
        PaymentReceipt receipt = paymentReceiptRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu thu"));

        Household h = receipt.getHousehold();
        String headFullName = residentRepository.findByHouseholdIdAndHeadTrueAndDeletedAtIsNull(h.getId())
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
                        h.getId(),
                        h.getHouseholdCode(),
                        h.getApartmentNo(),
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

    private String generateReceiptCode(LocalDate paymentDate) {
        String prefix = "PT-" + paymentDate.format(RECEIPT_MONTH_FORMAT) + "-";
        int nextSeq = paymentReceiptRepository.findTopByReceiptCodeStartingWithOrderByReceiptCodeDesc(prefix)
                .map(last -> {
                    String code = last.getReceiptCode();
                    String suffix = code.substring(prefix.length());
                    try {
                        return Integer.parseInt(suffix) + 1;
                    } catch (NumberFormatException e) {
                        return 1;
                    }
                })
                .orElse(1);
        return String.format("%s%04d", prefix, nextSeq);
    }
}
