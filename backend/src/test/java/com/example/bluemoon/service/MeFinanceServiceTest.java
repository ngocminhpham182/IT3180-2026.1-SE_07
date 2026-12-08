package com.example.bluemoon.service;

import com.example.bluemoon.dto.MyReceivableItemResponse;
import com.example.bluemoon.dto.MyReceivableSummaryResponse;
import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.exception.ResidentLinkRequiredException;
import com.example.bluemoon.model.*;
import com.example.bluemoon.model.enums.CalculationMethod;
import com.example.bluemoon.model.enums.FeeKind;
import com.example.bluemoon.model.enums.PaymentStatus;
import com.example.bluemoon.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MeFinanceServiceTest {

    @Mock
    private ResidentRepository residentRepository;
    @Mock
    private ReceivableRepository receivableRepository;
    @Mock
    private BillingPeriodRepository billingPeriodRepository;
    @Mock
    private PaymentReceiptRepository paymentReceiptRepository;
    @Mock
    private PaymentReceiptDetailRepository paymentReceiptDetailRepository;

    @InjectMocks
    private MeFinanceService meFinanceService;

    @Test
    void getMyReceivables_unlinkedUser_throwsResidentLinkRequired() {
        AppUser user = AppUser.builder().id(1L).residentId(null).build();
        assertThrows(ResidentLinkRequiredException.class,
                () -> meFinanceService.getMyReceivables(user, "ALL", null, 1, 20));
    }

    @Test
    void getMyReceivables_and_summary_returnsOwnHouseholdOnly() {
        AppUser user = AppUser.builder().id(1L).residentId(10L).build();
        Household h = Household.builder().id(2L).householdCode("H002").apartmentNo("A102").build();
        Resident res = Resident.builder().id(10L).household(h).build();

        BillingPeriod bp = new BillingPeriod();
        bp.setId(5L);
        bp.setName("Kỳ thu tháng 11/2026");
        bp.setStartDate(LocalDate.of(2026, 11, 1));

        FeeCategory fee = FeeCategory.builder()
                .id(1L).name("Phí quản lý").feeKind(FeeKind.MANDATORY)
                .calculationMethod(CalculationMethod.PER_AREA).build();

        Receivable r1 = Receivable.builder()
                .id(105L).household(h).billingPeriod(bp).feeCategory(fee)
                .quantity(new BigDecimal("80.0")).unitPriceApplied(new BigDecimal("10000"))
                .amountDue(new BigDecimal("800000")).paidAmount(new BigDecimal("400000"))
                .dueDate(LocalDate.of(2026, 12, 25)).build();

        when(residentRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(res));
        when(receivableRepository.findMandatoryByHouseholdId(2L, null)).thenReturn(List.of(r1));
        when(billingPeriodRepository.findFirstByGeneratedAtIsNotNullOrderByStartDateDescIdDesc())
                .thenReturn(Optional.of(bp));

        PageResponse<MyReceivableItemResponse> page = meFinanceService.getMyReceivables(user, "ALL", null, 1, 20);
        assertEquals(1, page.totalElements());
        assertEquals(PaymentStatus.PARTIALLY_PAID, page.content().get(0).status());
        assertEquals(new BigDecimal("400000"), page.content().get(0).outstandingAmount());

        MyReceivableSummaryResponse summary = meFinanceService.getMyReceivablesSummary(user);
        assertEquals("H002", summary.householdCode());
        assertEquals(new BigDecimal("800000"), summary.totalCurrentPeriodDue());
        assertEquals(new BigDecimal("400000"), summary.totalCurrentPeriodPaid());
        assertEquals(new BigDecimal("400000"), summary.totalPayableAmount());
    }

    @Test
    void getMyPaymentById_otherHouseholdReceipt_throwsAccessDenied() {
        AppUser user = AppUser.builder().id(1L).residentId(10L).build();
        Household h = Household.builder().id(2L).householdCode("H002").apartmentNo("A102").build();
        Resident res = Resident.builder().id(10L).household(h).build();

        when(residentRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(res));
        when(paymentReceiptRepository.findByIdAndHouseholdIdWithDetails(999L, 2L)).thenReturn(Optional.empty());
        when(paymentReceiptRepository.existsById(999L)).thenReturn(true);

        assertThrows(AccessDeniedException.class, () -> meFinanceService.getMyPaymentById(user, 999L));
    }
}
