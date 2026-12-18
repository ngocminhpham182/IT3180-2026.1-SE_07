package com.example.bluemoon.service;

import com.example.bluemoon.dto.CashPaymentRequest;
import com.example.bluemoon.dto.CashPaymentResponse;
import com.example.bluemoon.exception.*;
import com.example.bluemoon.model.*;
import com.example.bluemoon.model.enums.BillingPeriodStatus;
import com.example.bluemoon.model.enums.PaymentStatus;
import com.example.bluemoon.repository.HouseholdRepository;
import com.example.bluemoon.repository.PaymentReceiptRepository;
import com.example.bluemoon.repository.ReceivableRepository;
import com.example.bluemoon.repository.ResidentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private HouseholdRepository householdRepository;
    @Mock
    private ReceivableRepository receivableRepository;
    @Mock
    private PaymentReceiptRepository paymentReceiptRepository;
    @Mock
    private ResidentRepository residentRepository;

    @InjectMocks
    private PaymentService paymentService;

    private AppUser accountant() {
        return AppUser.builder().id(2L).username("ketoan").fullName("Trần Thị Kế Toán").build();
    }

    private Household activeHousehold() {
        return Household.builder().id(1L).householdCode("H001").apartmentNo("A101").status("ACTIVE").build();
    }

    private Receivable buildReceivable(Long id, Household h, BillingPeriod bp, BigDecimal due, BigDecimal paid, Long version) {
        FeeCategory fee = FeeCategory.builder().id(10L).code("QL").name("Phí quản lý").build();
        return Receivable.builder()
                .id(id).household(h).billingPeriod(bp).feeCategory(fee)
                .amountDue(due).paidAmount(paid).paymentStatus(PaymentStatus.UNPAID)
                .dueDate(LocalDate.of(2026, 11, 25)).version(version).build();
    }

    @Test
    void payCash_fullAndPartialPayment_success() {
        Household h = activeHousehold();
        BillingPeriod bp = new BillingPeriod();
        bp.setId(5L);
        bp.setStatus(BillingPeriodStatus.OPEN);

        Receivable r1 = buildReceivable(101L, h, bp, new BigDecimal("420000"), BigDecimal.ZERO, 0L);
        Receivable r2 = buildReceivable(102L, h, bp, new BigDecimal("420000"), BigDecimal.ZERO, 0L);

        when(householdRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(h));
        when(receivableRepository.findByIdForUpdate(101L)).thenReturn(Optional.of(r1));
        when(receivableRepository.findByIdForUpdate(102L)).thenReturn(Optional.of(r2));
        when(receivableRepository.saveAndFlush(any(Receivable.class))).thenAnswer(inv -> {
            Receivable saved = inv.getArgument(0);
            saved.setVersion(saved.getVersion() + 1);
            return saved;
        });
        when(paymentReceiptRepository.findTopByReceiptCodeStartingWithOrderByReceiptCodeDesc(anyString()))
                .thenReturn(Optional.empty());
        when(paymentReceiptRepository.save(any(PaymentReceipt.class))).thenAnswer(inv -> {
            PaymentReceipt pr = inv.getArgument(0);
            pr.setId(501L);
            pr.setCreatedAt(Instant.now());
            return pr;
        });

        CashPaymentRequest req = new CashPaymentRequest(
                1L,
                LocalDate.of(2026, 11, 23),
                "Nộp tại quầy",
                List.of(
                        new CashPaymentRequest.Item(101L, new BigDecimal("420000"), 0L),
                        new CashPaymentRequest.Item(102L, new BigDecimal("200000"), 0L)
                )
        );

        CashPaymentResponse res = paymentService.payCash(req, accountant());

        assertEquals(501L, res.receiptId());
        assertEquals("PT-202611-0001", res.receiptCode());
        assertEquals(new BigDecimal("620000"), res.totalAmount());
        assertEquals(PaymentStatus.PAID, res.items().get(0).status());
        assertEquals(BigDecimal.ZERO, res.items().get(0).outstandingAmount());
        assertEquals(PaymentStatus.PARTIALLY_PAID, res.items().get(1).status());
        assertEquals(new BigDecimal("220000"), res.items().get(1).outstandingAmount());
    }

    @Test
    void payCash_periodClosed_throwsPeriodClosed() {
        Household h = activeHousehold();
        BillingPeriod bp = new BillingPeriod();
        bp.setId(5L);
        bp.setStatus(BillingPeriodStatus.CLOSED);
        Receivable r = buildReceivable(101L, h, bp, new BigDecimal("420000"), BigDecimal.ZERO, 0L);

        when(householdRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(h));
        when(receivableRepository.findByIdForUpdate(101L)).thenReturn(Optional.of(r));

        CashPaymentRequest req = new CashPaymentRequest(
                1L, LocalDate.of(2026, 11, 23), null,
                List.of(new CashPaymentRequest.Item(101L, new BigDecimal("100000"), 0L))
        );

        assertThrows(BillingPeriodClosedException.class, () -> paymentService.payCash(req, accountant()));
    }

    @Test
    void payCash_versionMismatch_throwsVersionConflict() {
        Household h = activeHousehold();
        BillingPeriod bp = new BillingPeriod();
        bp.setId(5L);
        bp.setStatus(BillingPeriodStatus.OPEN);
        Receivable r = buildReceivable(101L, h, bp, new BigDecimal("420000"), BigDecimal.ZERO, 2L);

        when(householdRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(h));
        when(receivableRepository.findByIdForUpdate(101L)).thenReturn(Optional.of(r));

        CashPaymentRequest req = new CashPaymentRequest(
                1L, LocalDate.of(2026, 11, 23), null,
                List.of(new CashPaymentRequest.Item(101L, new BigDecimal("100000"), 1L))
        );

        VersionConflictException ex = assertThrows(VersionConflictException.class,
                () -> paymentService.payCash(req, accountant()));
        assertEquals(2L, ex.getCurrentVersion());
        assertEquals(1L, ex.getExpectedVersion());
    }

    @Test
    void payCash_overpayment_throwsInvalidPaymentAmount() {
        Household h = activeHousehold();
        BillingPeriod bp = new BillingPeriod();
        bp.setId(5L);
        bp.setStatus(BillingPeriodStatus.OPEN);
        Receivable r = buildReceivable(101L, h, bp, new BigDecimal("420000"), new BigDecimal("300000"), 1L);

        when(householdRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(h));
        when(receivableRepository.findByIdForUpdate(101L)).thenReturn(Optional.of(r));

        CashPaymentRequest req = new CashPaymentRequest(
                1L, LocalDate.of(2026, 11, 23), null,
                List.of(new CashPaymentRequest.Item(101L, new BigDecimal("200000"), 1L))
        );

        assertThrows(InvalidPaymentAmountException.class, () -> paymentService.payCash(req, accountant()));
    }

    @Test
    void payCash_inactiveHousehold_throwsHouseholdInactive() {
        Household h = Household.builder().id(1L).householdCode("H001").status("INACTIVE").build();
        when(householdRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(h));

        CashPaymentRequest req = new CashPaymentRequest(
                1L, LocalDate.of(2026, 11, 23), null,
                List.of(new CashPaymentRequest.Item(101L, new BigDecimal("100000"), 0L))
        );

        assertThrows(HouseholdInactiveException.class, () -> paymentService.payCash(req, accountant()));
    }
}
