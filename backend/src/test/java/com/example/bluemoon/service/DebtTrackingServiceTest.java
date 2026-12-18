package com.example.bluemoon.service;

import com.example.bluemoon.dto.HouseholdDebtItemResponse;
import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.dto.PeriodDebtSummaryResponse;
import com.example.bluemoon.exception.PeriodNotGeneratedException;
import com.example.bluemoon.model.*;
import com.example.bluemoon.model.enums.FeeKind;
import com.example.bluemoon.model.enums.PaymentStatus;
import com.example.bluemoon.repository.BillingPeriodRepository;
import com.example.bluemoon.repository.HouseholdRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DebtTrackingServiceTest {

    @Mock
    private BillingPeriodRepository billingPeriodRepository;
    @Mock
    private HouseholdRepository householdRepository;
    @Mock
    private ReceivableRepository receivableRepository;
    @Mock
    private ResidentRepository residentRepository;

    @InjectMocks
    private DebtTrackingService debtTrackingService;

    @Test
    void getHouseholdDebts_notGenerated_throwsPeriodNotGenerated() {
        BillingPeriod bp = new BillingPeriod();
        bp.setId(1L);
        bp.setGeneratedAt(null);
        when(billingPeriodRepository.findById(1L)).thenReturn(Optional.of(bp));

        assertThrows(PeriodNotGeneratedException.class,
                () -> debtTrackingService.getHouseholdDebts(1L, "ALL", null, 1, 20));
    }

    @Test
    void getHouseholdDebts_and_summary_aggregatesCorrectly() {
        BillingPeriod bp = new BillingPeriod();
        bp.setId(5L);
        bp.setCode("KY_2026_11");
        bp.setName("Kỳ thu tháng 11/2026");
        bp.setGeneratedAt(Instant.now());

        Household h1 = Household.builder().id(1L).householdCode("H001").apartmentNo("A101").build();
        Household h2 = Household.builder().id(2L).householdCode("H002").apartmentNo("A102").build();
        FeeCategory fee = FeeCategory.builder().id(10L).name("Phí QL").feeKind(FeeKind.MANDATORY).build();

        Receivable r1 = Receivable.builder()
                .id(1L).household(h1).billingPeriod(bp).feeCategory(fee)
                .amountDue(new BigDecimal("400000")).paidAmount(new BigDecimal("400000"))
                .dueDate(LocalDate.of(2026, 11, 25)).build();
        Receivable r2 = Receivable.builder()
                .id(2L).household(h2).billingPeriod(bp).feeCategory(fee)
                .amountDue(new BigDecimal("600000")).paidAmount(new BigDecimal("200000"))
                .dueDate(LocalDate.of(2026, 11, 1)).build();

        when(billingPeriodRepository.findById(5L)).thenReturn(Optional.of(bp));
        when(receivableRepository.findMandatoryByBillingPeriodId(5L)).thenReturn(List.of(r1, r2));
        when(residentRepository.findByHouseholdIdAndHeadTrueAndDeletedAtIsNull(1L))
                .thenReturn(Optional.of(Resident.builder().fullName("Nguyễn Văn A").phone("0901").build()));
        when(residentRepository.findByHouseholdIdAndHeadTrueAndDeletedAtIsNull(2L))
                .thenReturn(Optional.of(Resident.builder().fullName("Lê Văn B").phone("0902").build()));

        PageResponse<HouseholdDebtItemResponse> debts = debtTrackingService.getHouseholdDebts(
                5L, "PARTIALLY_PAID", null, 1, 20
        );
        assertEquals(1, debts.totalElements());
        assertEquals("H002", debts.content().get(0).householdCode());
        assertEquals(PaymentStatus.PARTIALLY_PAID, debts.content().get(0).status());
        assertEquals(new BigDecimal("400000"), debts.content().get(0).outstandingAmount());

        PeriodDebtSummaryResponse summary = debtTrackingService.getDebtSummary(5L);
        assertEquals(2, summary.totalHouseholds());
        assertEquals(1, summary.paidHouseholdsCount());
        assertEquals(1, summary.partiallyPaidHouseholdsCount());
        assertEquals(new BigDecimal("1000000"), summary.totalAmountDue());
        assertEquals(new BigDecimal("600000"), summary.totalAmountPaid());
        assertEquals(new BigDecimal("400000"), summary.totalOutstandingAmount());
        assertEquals(60.0, summary.completionRate());
    }
}
