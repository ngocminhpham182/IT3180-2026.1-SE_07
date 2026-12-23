package com.example.bluemoon.service;

import com.example.bluemoon.dto.BillingGenerationResponse;
import com.example.bluemoon.dto.BillingPeriodResponse;
import com.example.bluemoon.dto.FeeGenerationAggregate;
import com.example.bluemoon.dto.FeeGenerationSummary;
import com.example.bluemoon.dto.ManualFeeAggregate;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.BillingPeriod;
import com.example.bluemoon.model.enums.BillingPeriodStatus;
import com.example.bluemoon.repository.BillingPeriodRepository;
import com.example.bluemoon.repository.ReceivableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillingGenerationServiceTest {

    private static final long PERIOD_ID = 2L;

    @Mock
    private BillingPeriodRepository billingPeriodRepository;
    @Mock
    private ReceivableRepository receivableRepository;
    @Mock
    private ParkingBillingService parkingBillingService;
    @InjectMocks
    private BillingGenerationService service;

    private final BillingPeriod period = new BillingPeriod();
    private final AppUser user = new AppUser();

    @BeforeEach
    void setUp() {
        period.setId(PERIOD_ID);
        period.setStatus(BillingPeriodStatus.OPEN);
        user.setId(9L);
        when(billingPeriodRepository.findByIdForUpdate(PERIOD_ID)).thenReturn(Optional.of(period));
        when(receivableRepository.countEligibleFees()).thenReturn(8L);
        when(receivableRepository.findHouseholdIdsToGenerate()).thenReturn(List.of(1L, 2L));
        FeeGenerationAggregate management = fee(FeeGenerationAggregate.class, 1L, 2L, "1000000");
        when(receivableRepository.getGenerationAggregates()).thenReturn(List.of(management));
    }

    @Test
    @DisplayName("Xem trước gồm cả phí gửi xe sẽ lập và khoản thu hộ chưa nhập, không ghi dữ liệu")
    void dryRun_listsEveryFee() {
        ManualFeeAggregate electricity = manual(3L, 0L, "0", true);
        ManualFeeAggregate car = manual(6L, 0L, "0", false);
        when(receivableRepository.getManualFeeAggregates(PERIOD_ID)).thenReturn(List.of(electricity, car));
        ParkingBillingService.Preview parking = new ParkingBillingService.Preview();
        parking.add(6L, computed(1L, "1200000", null));
        parking.add(6L, computed(3L, "1200000", null));
        when(parkingBillingService.preview(PERIOD_ID, user)).thenReturn(parking);

        BillingGenerationResponse result = service.generate(PERIOD_ID, true, user);

        assertEquals(List.of(1L, 3L, 6L),
                result.byFee().stream().map(FeeGenerationSummary::feeCategoryId).toList());
        assertTrue(result.byFee().get(1).inputRequired());
        assertEquals(2, result.byFee().get(2).receivableCount());
        assertEquals(4, result.generatedReceivables());
        assertEquals(3, result.householdCount());
        assertEquals(new BigDecimal("3400000"), result.totalAmount());
        assertNull(period.getGeneratedAt());
        verify(receivableRepository, never()).generateReceivables(anyLong(), anyLong());
        verify(parkingBillingService, never()).generateLenient(anyLong(), any());
    }

    @Test
    @DisplayName("Lập thật thì kỳ được trả về là đã lập và phí gửi xe chỉ tính một lần")
    void generate_marksPeriodGenerated() {
        ManualFeeAggregate car = manual(6L, 1L, "1200000", false);
        when(receivableRepository.getManualFeeAggregates(PERIOD_ID)).thenReturn(List.of(car));
        when(receivableRepository.generateReceivables(PERIOD_ID, 9L)).thenReturn(2);
        assertFalse(BillingPeriodResponse.from(period).generated());

        BillingGenerationResponse result = service.generate(PERIOD_ID, false, user);

        assertTrue(BillingPeriodResponse.from(period).generated());
        assertEquals(3, result.generatedReceivables());
        assertEquals(new BigDecimal("2200000"), result.totalAmount());
        verify(parkingBillingService).generateLenient(PERIOD_ID, user);
        verify(parkingBillingService, never()).preview(anyLong(), any());
    }

    @Test
    @DisplayName("Xe thay đổi số lượng: xem trước chỉ cộng phần chênh lệch, không đếm trùng khoản")
    void preview_countsOnlyDifference() {
        ParkingBillingService.Preview parking = new ParkingBillingService.Preview();
        parking.add(7L, computed(1L, "240000", "120000"));

        assertEquals(0, parking.count(7L));
        assertEquals(new BigDecimal("120000"), parking.amount(7L));
        // Chỉ dùng phần dựng sẵn để tránh cảnh báo stub thừa.
        when(receivableRepository.getManualFeeAggregates(PERIOD_ID)).thenReturn(List.of());
        when(parkingBillingService.preview(PERIOD_ID, user)).thenReturn(parking);
        assertEquals(2, service.generate(PERIOD_ID, true, user).generatedReceivables());
    }

    private static UtilityChargeService.Computed computed(Long householdId, String amount, String oldAmount) {
        UtilityChargeService.Computed c = new UtilityChargeService.Computed();
        c.householdId = householdId;
        c.amount = new BigDecimal(amount);
        c.existing = oldAmount == null ? null
                : Map.of("receivableId", 5L, "amount", new BigDecimal(oldAmount));
        return c;
    }

    private static ManualFeeAggregate manual(Long id, Long count, String amount, boolean inputRequired) {
        ManualFeeAggregate item = fee(ManualFeeAggregate.class, id, count, amount);
        when(item.getInputRequired()).thenReturn(inputRequired);
        return item;
    }

    private static <T extends FeeGenerationAggregate> T fee(Class<T> type, Long id, Long count, String amount) {
        T item = mock(type);
        when(item.getFeeCategoryId()).thenReturn(id);
        when(item.getReceivableCount()).thenReturn(count);
        when(item.getTotalAmount()).thenReturn(new BigDecimal(amount));
        return item;
    }
}
