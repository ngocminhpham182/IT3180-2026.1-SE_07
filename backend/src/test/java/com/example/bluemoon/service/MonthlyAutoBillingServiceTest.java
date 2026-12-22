package com.example.bluemoon.service;

import com.example.bluemoon.dto.FeeNoticeRequest;
import com.example.bluemoon.dto.NotificationBatchResponse;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.BillingPeriod;
import com.example.bluemoon.model.FeeCategory;
import com.example.bluemoon.model.NotificationBatch;
import com.example.bluemoon.model.enums.*;
import com.example.bluemoon.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MonthlyAutoBillingServiceTest {

    @Mock
    private BillingPeriodRepository billingPeriodRepository;
    @Mock
    private FeeCategoryRepository feeCategoryRepository;
    @Mock
    private ReceivableRepository receivableRepository;
    @Mock
    private NotificationBatchRepository notificationBatchRepository;
    @Mock
    private AppUserRepository appUserRepository;
    @Mock
    private NotificationService notificationService;
    @Mock
    private ParkingBillingService parkingBillingService;

    private Clock clock;
    private MonthlyAutoBillingService service;
    private AppUser bqtUser;

    @BeforeEach
    void setUp() {
        clock = Clock.fixed(Instant.parse("2027-01-01T00:00:00Z"), ZoneId.of("Asia/Ho_Chi_Minh"));
        service = new MonthlyAutoBillingService(
                billingPeriodRepository,
                feeCategoryRepository,
                receivableRepository,
                notificationBatchRepository,
                appUserRepository,
                notificationService,
                parkingBillingService,
                clock
        );
        bqtUser = new AppUser();
        bqtUser.setId(1L);
        bqtUser.setUsername("bqt01");
        bqtUser.setActive(true);
    }

    @Test
    void runForMonth_createsPeriod_generatesAllMonthlyFixedAndAreaFees_andSendsNotices() {
        FeeCategory managementFee = FeeCategory.builder()
                .id(1L).code("FEE-QL-09").name("Phí quản lý chung cư")
                .feeKind(FeeKind.MANDATORY).billingCycle(BillingCycle.MONTHLY)
                .calculationMethod(CalculationMethod.PER_AREA).unitPrice(new BigDecimal("7000"))
                .dueDay(28).active(true).build();
        FeeCategory serviceFee = FeeCategory.builder()
                .id(2L).code("FEE-DV").name("Phí dịch vụ chung cư")
                .feeKind(FeeKind.MANDATORY).billingCycle(BillingCycle.MONTHLY)
                .calculationMethod(CalculationMethod.PER_AREA).unitPrice(new BigDecimal("5000"))
                .dueDay(28).active(true).build();
        FeeCategory internetFee = FeeCategory.builder()
                .id(3L).code("FEE-INTERNET").name("Tiền Internet")
                .feeKind(FeeKind.MANDATORY).billingCycle(BillingCycle.MONTHLY)
                .calculationMethod(CalculationMethod.MANUAL).unitPrice(BigDecimal.ZERO)
                .dueDay(28).active(true).build();
        FeeCategory fixedFee = FeeCategory.builder()
                .id(5L).code("FEE-VS").name("Phí vệ sinh cố định")
                .feeKind(FeeKind.MANDATORY).billingCycle(BillingCycle.MONTHLY)
                .calculationMethod(CalculationMethod.FIXED).unitPrice(new BigDecimal("50000"))
                .dueDay(28).active(true).build();
        FeeCategory oneTimeFee = FeeCategory.builder()
                .id(4L).code("FEE-QL-OT").name("Phí quản lý chung cư đột xuất")
                .feeKind(FeeKind.MANDATORY).billingCycle(BillingCycle.ONE_TIME)
                .calculationMethod(CalculationMethod.FIXED).unitPrice(new BigDecimal("100000"))
                .dueDay(28).active(true).build();

        when(appUserRepository.findActiveByRoleCode("BQT")).thenReturn(List.of(bqtUser));
        when(billingPeriodRepository.findByCode("PERIOD-202701")).thenReturn(Optional.empty());
        when(billingPeriodRepository.findFirstByStartDateLessThanEqualAndEndDateGreaterThanEqual(
                LocalDate.of(2027, 1, 31), LocalDate.of(2027, 1, 1))).thenReturn(Optional.empty());
        when(billingPeriodRepository.saveAndFlush(any(BillingPeriod.class))).thenAnswer(inv -> {
            BillingPeriod bp = inv.getArgument(0);
            if (bp.getId() == null) bp.setId(50L);
            return bp;
        });
        when(feeCategoryRepository.search(FeeKind.MANDATORY, true, ""))
                .thenReturn(List.of(managementFee, serviceFee, internetFee, fixedFee, oneTimeFee));
        when(receivableRepository.generateReceivablesForFeeCategories(eq(50L), eq(1L), anyList()))
                .thenReturn(40);
        when(notificationBatchRepository.findFirstByTypeAndBillingPeriod_IdOrderByIdAsc(
                NotificationType.FEE_NOTICE, 50L)).thenReturn(Optional.empty());
        when(notificationService.sendFeeNotices(eq(50L), any(FeeNoticeRequest.class), eq(bqtUser)))
                .thenReturn(new NotificationBatchResponse(
                        99L, NotificationType.FEE_NOTICE, NotificationPriority.IMPORTANT,
                        "Thông báo thu phí Kỳ thu phí tháng 01/2027", "",
                        NotificationTargetType.ALL_HOUSEHOLDS, 50L, "PERIOD-202701",
                        NotificationBatchStatus.COMPLETED, 20, 20, 0, 0, 0L,
                        List.of(), List.of(), "bqt01", Instant.now(clock)
                ));

        MonthlyAutoBillingService.AutoBillingResult result = service.runForMonth(YearMonth.of(2027, 1));

        assertEquals(50L, result.billingPeriodId());
        assertEquals("PERIOD-202701", result.periodCode());
        assertTrue(result.periodCreated());
        assertEquals(40, result.receivablesGenerated());
        assertTrue(result.notificationsSent());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Long>> feeIdsCaptor = ArgumentCaptor.forClass(List.class);
        verify(receivableRepository).generateReceivablesForFeeCategories(eq(50L), eq(1L), feeIdsCaptor.capture());
        assertEquals(List.of(1L, 2L, 5L), feeIdsCaptor.getValue());

        // Phí gửi xe phải được lập trước khi phát thông báo thu phí.
        org.mockito.InOrder order = org.mockito.Mockito.inOrder(parkingBillingService, notificationService);
        order.verify(parkingBillingService).generateLenient(50L, bqtUser);
        order.verify(notificationService).sendFeeNotices(eq(50L), any(FeeNoticeRequest.class), eq(bqtUser));
    }

    @Test
    void runForMonth_alreadyGeneratedAndNotified_isIdempotent() {
        BillingPeriod existing = new BillingPeriod();
        existing.setId(1L);
        existing.setCode("PERIOD-202612");
        existing.setName("Kỳ thu phí tháng 12/2026");
        existing.setStartDate(LocalDate.of(2026, 12, 1));
        existing.setEndDate(LocalDate.of(2026, 12, 31));
        existing.setStatus(BillingPeriodStatus.OPEN);
        existing.setGeneratedAt(Instant.parse("2026-12-01T00:00:05Z"));

        when(appUserRepository.findActiveByRoleCode("BQT")).thenReturn(List.of(bqtUser));
        when(billingPeriodRepository.findByCode("PERIOD-202612")).thenReturn(Optional.of(existing));
        when(notificationBatchRepository.findFirstByTypeAndBillingPeriod_IdOrderByIdAsc(
                NotificationType.FEE_NOTICE, 1L)).thenReturn(Optional.of(new NotificationBatch()));

        MonthlyAutoBillingService.AutoBillingResult result = service.runForMonth(YearMonth.of(2026, 12));

        assertEquals(1L, result.billingPeriodId());
        assertFalse(result.periodCreated());
        assertEquals(0, result.receivablesGenerated());
        assertFalse(result.notificationsSent());

        verify(receivableRepository, never()).generateReceivablesForFeeCategories(anyLong(), anyLong(), anyList());
        verify(notificationService, never()).sendFeeNotices(anyLong(), any(), any());
    }

    @Test
    void runForMonth_noMatchingFees_doesNotMarkGeneratedOrNotify() {
        FeeCategory electricityFee = FeeCategory.builder()
                .id(5L).code("FEE-DIEN").name("Tiền điện")
                .feeKind(FeeKind.MANDATORY).billingCycle(BillingCycle.MONTHLY)
                .calculationMethod(CalculationMethod.MANUAL).unitPrice(BigDecimal.ZERO)
                .dueDay(25).active(true).build();

        when(appUserRepository.findActiveByRoleCode("BQT")).thenReturn(List.of(bqtUser));
        when(billingPeriodRepository.findByCode("PERIOD-202702")).thenReturn(Optional.empty());
        when(billingPeriodRepository.findFirstByStartDateLessThanEqualAndEndDateGreaterThanEqual(
                LocalDate.of(2027, 2, 28), LocalDate.of(2027, 2, 1))).thenReturn(Optional.empty());
        when(billingPeriodRepository.saveAndFlush(any(BillingPeriod.class))).thenAnswer(inv -> {
            BillingPeriod bp = inv.getArgument(0);
            bp.setId(51L);
            return bp;
        });
        when(feeCategoryRepository.search(FeeKind.MANDATORY, true, ""))
                .thenReturn(List.of(electricityFee));

        MonthlyAutoBillingService.AutoBillingResult result = service.runForMonth(YearMonth.of(2027, 2));

        assertTrue(result.periodCreated());
        assertEquals(0, result.receivablesGenerated());
        assertFalse(result.notificationsSent());
        verify(receivableRepository, never()).generateReceivablesForFeeCategories(anyLong(), anyLong(), anyList());
        verify(notificationService, never()).sendFeeNotices(anyLong(), any(), any());
    }
}
