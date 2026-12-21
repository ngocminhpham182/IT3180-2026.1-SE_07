package com.example.bluemoon.service;

import com.example.bluemoon.dto.BroadcastNotificationRequest;
import com.example.bluemoon.dto.DebtReminderRequest;
import com.example.bluemoon.dto.FeeNoticeRequest;
import com.example.bluemoon.dto.NotificationBatchResponse;
import com.example.bluemoon.dto.ReceivableDueRow;
import com.example.bluemoon.exception.AlreadyNotifiedException;
import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.exception.HouseholdInactiveException;
import com.example.bluemoon.exception.NoOverdueHouseholdsException;
import com.example.bluemoon.exception.NoTargetHouseholdsException;
import com.example.bluemoon.exception.PeriodNotGeneratedException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.BillingPeriod;
import com.example.bluemoon.model.Household;
import com.example.bluemoon.model.HouseholdNotification;
import com.example.bluemoon.model.NotificationBatch;
import com.example.bluemoon.model.enums.NotificationBatchStatus;
import com.example.bluemoon.model.enums.NotificationDeliveryStatus;
import com.example.bluemoon.model.enums.NotificationPriority;
import com.example.bluemoon.model.enums.NotificationTargetType;
import com.example.bluemoon.model.enums.NotificationType;
import com.example.bluemoon.repository.BillingPeriodRepository;
import com.example.bluemoon.repository.HouseholdNotificationRepository;
import com.example.bluemoon.repository.HouseholdRepository;
import com.example.bluemoon.repository.NotificationBatchRepository;
import com.example.bluemoon.repository.ReceivableRepository;
import com.example.bluemoon.service.notification.NotificationChannel;
import com.example.bluemoon.service.notification.NotificationDeliveryException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class NotificationServiceTest {

    private static final Long PERIOD_ID = 5L;
    // 03/12/2026 theo giờ Việt Nam.
    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-12-03T06:00:00Z"),
            ZoneId.of("Asia/Ho_Chi_Minh")
    );

    @Mock
    private BillingPeriodRepository billingPeriodRepository;
    @Mock
    private NotificationBatchRepository notificationBatchRepository;
    @Mock
    private HouseholdNotificationRepository householdNotificationRepository;
    @Mock
    private HouseholdRepository householdRepository;
    @Mock
    private ReceivableRepository receivableRepository;
    @Mock
    private NotificationChannel notificationChannel;

    private NotificationService service;
    private AppUser accountant;
    private BillingPeriod period;

    @BeforeEach
    void setUp() {
        service = new NotificationService(
                billingPeriodRepository,
                notificationBatchRepository,
                householdNotificationRepository,
                householdRepository,
                new HouseholdDueService(receivableRepository, CLOCK),
                notificationChannel,
                CLOCK
        );

        accountant = AppUser.builder().id(9L).username("ketoan").fullName("Trần Kế Toán").build();

        period = new BillingPeriod();
        period.setId(PERIOD_ID);
        period.setCode("KY_2026_11");
        period.setName("Kỳ thu tháng 11/2026");
        period.setGeneratedAt(Instant.parse("2026-11-01T02:00:00Z"));

        when(billingPeriodRepository.findByIdForUpdate(PERIOD_ID)).thenReturn(Optional.of(period));
        when(notificationBatchRepository.save(any(NotificationBatch.class)))
                .thenAnswer(invocation -> {
                    NotificationBatch batch = invocation.getArgument(0);
                    if (batch.getId() == null) {
                        batch.setId(12L);
                    }
                    return batch;
                });
        when(householdRepository.getReferenceById(anyLong()))
                .thenAnswer(invocation ->
                        Household.builder().id(invocation.getArgument(0)).build());
        when(householdRepository.findHouseholdIdsWithActiveResidentAccount())
                .thenReturn(Set.of(1L, 2L));
        when(householdRepository.findHouseholdIdsWithHeadPhone()).thenReturn(Set.of());
    }

    private static ReceivableDueRow row(long householdId, String amount, String dueDate) {
        return new ReceivableDueRow() {
            @Override
            public Long getHouseholdId() {
                return householdId;
            }

            @Override
            public String getHouseholdCode() {
                return "H00" + householdId;
            }

            @Override
            public String getApartmentNo() {
                return "A10" + householdId;
            }

            @Override
            public BigDecimal getAmountDue() {
                return new BigDecimal(amount);
            }

            @Override
            public LocalDate getDueDate() {
                return LocalDate.parse(dueDate);
            }
        };
    }

    private void givenDues(ReceivableDueRow... rows) {
        when(receivableRepository.findMandatoryDueRowsOfActiveHouseholds(PERIOD_ID))
                .thenReturn(List.of(rows));
    }

    @SuppressWarnings("unchecked")
    private List<HouseholdNotification> savedNotifications() {
        ArgumentCaptor<List<HouseholdNotification>> captor = ArgumentCaptor.forClass(List.class);
        verify(householdNotificationRepository).saveAll(captor.capture());
        return captor.getValue();
    }

    // ---------------------------------------------------------------- US-24

    @Test
    @DisplayName("US-24 AC3: kỳ chưa lập danh sách thì không phát được thông báo")
    void feeNotices_periodNotGenerated() {
        period.setGeneratedAt(null);

        PeriodNotGeneratedException ex = assertThrows(
                PeriodNotGeneratedException.class,
                () -> service.sendFeeNotices(PERIOD_ID, null, accountant)
        );

        assertEquals(PERIOD_ID, ex.getBillingPeriodId());
        verify(notificationBatchRepository, never()).save(any());
    }

    @Test
    @DisplayName("US-24: kỳ thu không tồn tại trả NOT_FOUND")
    void feeNotices_periodNotFound() {
        when(billingPeriodRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.sendFeeNotices(99L, null, accountant)
        );
    }

    @Test
    @DisplayName("US-24 AC4: không gửi trùng thông báo thu phí cho cùng một kỳ")
    void feeNotices_alreadyNotified() {
        NotificationBatch existing = NotificationBatch.builder()
                .id(7L)
                .createdAt(Instant.parse("2026-11-02T03:00:00Z"))
                .build();
        when(notificationBatchRepository.findFirstByTypeAndBillingPeriod_IdOrderByIdAsc(
                NotificationType.FEE_NOTICE, PERIOD_ID
        )).thenReturn(Optional.of(existing));

        AlreadyNotifiedException ex = assertThrows(
                AlreadyNotifiedException.class,
                () -> service.sendFeeNotices(PERIOD_ID, null, accountant)
        );

        assertEquals(7L, ex.getBatchId());
        assertEquals(existing.getCreatedAt(), ex.getSentAt());
        verify(householdNotificationRepository, never()).saveAll(anyList());
    }

    @Test
    @DisplayName("US-24 AC1/AC2: gửi tổng tiền từng hộ, hộ thiếu liên hệ được ghi nhận SKIPPED")
    void feeNotices_sendsTotalsAndSkipsMissingContact() {
        givenDues(
                row(1, "420000.00", "2026-11-25"),
                row(1, "200000.00", "2026-11-20"),
                row(3, "300000.00", "2026-11-25")
        );

        NotificationBatchResponse response = service.sendFeeNotices(
                PERIOD_ID,
                new FeeNoticeRequest("Kính mời Quý cư dân thanh toán đúng hạn."),
                accountant
        );

        assertEquals(NotificationType.FEE_NOTICE, response.type());
        assertEquals(NotificationPriority.IMPORTANT, response.priority());
        assertEquals("KY_2026_11", response.billingPeriodCode());
        assertEquals(2, response.totalTargets());
        assertEquals(1, response.sentCount());
        assertEquals(0, response.failedCount());
        assertEquals(1, response.skippedCount());
        assertEquals(NotificationBatchStatus.PARTIAL_FAILURE, response.status());
        assertEquals(1, response.skippedHouseholds().size());
        assertEquals(3L, response.skippedHouseholds().get(0).householdId());
        assertEquals("MISSING_CONTACT", response.skippedHouseholds().get(0).reason());

        List<HouseholdNotification> saved = savedNotifications();
        HouseholdNotification first = saved.get(0);
        assertEquals(NotificationDeliveryStatus.SENT, first.getDeliveryStatus());
        assertEquals(0, new BigDecimal("620000").compareTo(first.getAmountDue()));
        assertEquals(LocalDate.of(2026, 11, 20), first.getDueDate());
        assertTrue(first.getContent().contains("620.000 VND"));
        assertTrue(first.getContent().contains("A101"));
        assertTrue(first.getContent().contains("Kính mời Quý cư dân"));
        assertNotNull(first.getSentAt());

        assertEquals(NotificationDeliveryStatus.SKIPPED, saved.get(1).getDeliveryStatus());
        assertNull(saved.get(1).getSentAt());
        verify(notificationChannel, times(1)).deliver(any());
    }

    @Test
    @DisplayName("US-24: chủ hộ có số điện thoại được xem là có thông tin liên hệ")
    void feeNotices_headPhoneCountsAsContact() {
        givenDues(row(3, "300000.00", "2026-11-25"));
        when(householdRepository.findHouseholdIdsWithHeadPhone()).thenReturn(Set.of(3L));

        NotificationBatchResponse response = service.sendFeeNotices(PERIOD_ID, null, accountant);

        assertEquals(1, response.sentCount());
        assertEquals(NotificationBatchStatus.COMPLETED, response.status());
    }

    // ---------------------------------------------------------------- US-25

    @Test
    @DisplayName("US-25 AC3: không có hộ quá hạn thì báo NO_OVERDUE_HOUSEHOLDS")
    void debtReminders_noOverdueHouseholds() {
        givenDues(row(1, "420000.00", "2026-12-25"));

        NoOverdueHouseholdsException ex = assertThrows(
                NoOverdueHouseholdsException.class,
                () -> service.sendDebtReminders(PERIOD_ID, null, accountant)
        );

        assertEquals(PERIOD_ID, ex.getBillingPeriodId());
        verify(notificationBatchRepository, never()).save(any());
    }

    @Test
    @DisplayName("US-25: mặc định chỉ nhắc hộ quá hạn, overdueOnly=false nhắc mọi hộ còn nợ")
    void debtReminders_overdueOnlyFilter() {
        givenDues(
                row(1, "420000.00", "2026-11-25"),
                row(2, "300000.00", "2026-12-25")
        );

        NotificationBatchResponse overdue =
                service.sendDebtReminders(PERIOD_ID, null, accountant);
        assertEquals(1, overdue.totalTargets());
        assertEquals(NotificationType.DEBT_REMINDER, overdue.type());

        List<HouseholdNotification> saved = savedNotifications();
        assertEquals(1L, saved.get(0).getHousehold().getId());
        assertTrue(saved.get(0).getContent().contains("420.000 VND"));
        assertTrue(saved.get(0).getContent().contains("quá hạn"));

        NotificationBatchResponse all = service.sendDebtReminders(
                PERIOD_ID,
                new DebtReminderRequest(false, null),
                accountant
        );
        assertEquals(2, all.totalTargets());
    }

    @Test
    @DisplayName("US-25 AC2: hộ gửi lỗi được ghi nhận FAILED và gửi lại thành công")
    void debtReminders_failureThenRetry() {
        givenDues(
                row(1, "420000.00", "2026-11-25"),
                row(2, "300000.00", "2026-11-25")
        );
        doThrow(new NotificationDeliveryException("Mất kết nối"))
                .when(notificationChannel)
                .deliver(argThat(n -> n.getHousehold().getId().equals(2L)));

        NotificationBatchResponse response =
                service.sendDebtReminders(PERIOD_ID, null, accountant);

        assertEquals(1, response.sentCount());
        assertEquals(1, response.failedCount());
        assertEquals(NotificationBatchStatus.PARTIAL_FAILURE, response.status());
        assertEquals("DELIVERY_CHANNEL_ERROR", response.failedHouseholds().get(0).reason());

        // Gửi lại
        HouseholdNotification failed = savedNotifications().get(1);
        failed.setHousehold(
                Household.builder().id(2L).householdCode("H002").apartmentNo("A102").build()
        );
        NotificationBatch batch = NotificationBatch.builder()
                .id(12L)
                .type(NotificationType.DEBT_REMINDER)
                .totalTargets(2)
                .sentCount(1)
                .failedCount(1)
                .status(NotificationBatchStatus.PARTIAL_FAILURE)
                .build();
        when(notificationBatchRepository.findByIdForUpdate(12L)).thenReturn(Optional.of(batch));
        when(householdNotificationRepository.findByBatch_IdAndDeliveryStatusInOrderByIdAsc(
                12L, List.of(NotificationDeliveryStatus.FAILED)
        )).thenReturn(List.of(failed));
        reset(notificationChannel);

        NotificationBatchResponse retried = service.retry(12L);

        assertEquals(2, retried.sentCount());
        assertEquals(0, retried.failedCount());
        assertEquals(NotificationBatchStatus.COMPLETED, retried.status());
        assertEquals(NotificationDeliveryStatus.SENT, failed.getDeliveryStatus());
        assertNull(failed.getFailureReason());
    }

    @Test
    @DisplayName("US-25: gửi lại khi không còn hộ FAILED trả NO_TARGET_HOUSEHOLDS")
    void retry_nothingFailed() {
        when(notificationBatchRepository.findByIdForUpdate(12L))
                .thenReturn(Optional.of(NotificationBatch.builder().id(12L).build()));
        when(householdNotificationRepository.findByBatch_IdAndDeliveryStatusInOrderByIdAsc(
                12L, List.of(NotificationDeliveryStatus.FAILED)
        )).thenReturn(List.of());

        assertThrows(NoTargetHouseholdsException.class, () -> service.retry(12L));
    }

    // ---------------------------------------------------------------- US-26

    private static BroadcastNotificationRequest broadcast(
            NotificationType type,
            NotificationPriority priority,
            NotificationTargetType targetType,
            List<Long> householdIds,
            List<Integer> floors
    ) {
        return new BroadcastNotificationRequest(
                type,
                priority,
                "  Thông báo lịch cắt nước  ",
                "Tạm ngưng cấp nước từ 09:00 đến 14:00.",
                targetType,
                householdIds,
                floors
        );
    }

    private static Household household(long id, String status) {
        return Household.builder()
                .id(id)
                .householdCode("H00" + id)
                .apartmentNo("A10" + id)
                .status(status)
                .build();
    }

    @Test
    @DisplayName("US-26 AC3/AC5: thiếu danh sách hộ hoặc tầng bị từ chối theo từng trường")
    void broadcast_requiresTargets() {
        AppValidationException group = assertThrows(
                AppValidationException.class,
                () -> service.broadcast(
                        broadcast(NotificationType.UTILITY, null,
                                NotificationTargetType.HOUSEHOLD_GROUP, List.of(), null),
                        accountant
                )
        );
        assertTrue(group.getErrors().containsKey("householdIds"));

        AppValidationException floor = assertThrows(
                AppValidationException.class,
                () -> service.broadcast(
                        broadcast(NotificationType.UTILITY, null,
                                NotificationTargetType.BY_FLOOR, null, null),
                        accountant
                )
        );
        assertTrue(floor.getErrors().containsKey("floors"));

        AppValidationException type = assertThrows(
                AppValidationException.class,
                () -> service.broadcast(
                        broadcast(NotificationType.FEE_NOTICE, null,
                                NotificationTargetType.ALL_HOUSEHOLDS, null, null),
                        accountant
                )
        );
        assertTrue(type.getErrors().containsKey("type"));
    }

    @Test
    @DisplayName("US-26: gửi theo nhóm hộ, bỏ hộ ngừng hoạt động, ưu tiên IMPORTANT cho điện/nước")
    void broadcast_group() {
        when(householdRepository.findByIdInAndDeletedAtIsNull(List.of(1L, 2L, 4L)))
                .thenReturn(List.of(
                        household(2, "ACTIVE"),
                        household(1, "ACTIVE"),
                        household(4, "INACTIVE")
                ));

        NotificationBatchResponse response = service.broadcast(
                broadcast(NotificationType.UTILITY, NotificationPriority.NORMAL,
                        NotificationTargetType.HOUSEHOLD_GROUP, List.of(1L, 2L, 2L, 4L), null),
                accountant
        );

        assertEquals(2, response.totalTargets());
        assertEquals(2, response.sentCount());
        assertEquals(NotificationBatchStatus.COMPLETED, response.status());
        assertEquals(NotificationPriority.IMPORTANT, response.priority());
        assertEquals("Thông báo lịch cắt nước", response.title());
        assertNull(response.billingPeriodId());

        List<HouseholdNotification> saved = savedNotifications();
        assertEquals(1L, saved.get(0).getHousehold().getId());
        assertEquals(2L, saved.get(1).getHousehold().getId());
    }

    @Test
    @DisplayName("US-26: thông báo chung mặc định NORMAL và gửi theo tầng")
    void broadcast_byFloorGeneral() {
        when(householdRepository.findByApartment_FloorInAndStatusAndDeletedAtIsNullOrderByHouseholdCodeAsc(
                List.of((short) 3), "ACTIVE"
        )).thenReturn(List.of(household(1, "ACTIVE")));

        NotificationBatchResponse response = service.broadcast(
                broadcast(NotificationType.GENERAL, null,
                        NotificationTargetType.BY_FLOOR, null, List.of(3)),
                accountant
        );

        assertEquals(NotificationPriority.NORMAL, response.priority());
        assertEquals(1, response.totalTargets());
    }

    @Test
    @DisplayName("US-26: hộ không tồn tại, hộ ngừng hoạt động, không có hộ phù hợp")
    void broadcast_invalidTargets() {
        when(householdRepository.findByIdInAndDeletedAtIsNull(List.of(8L))).thenReturn(List.of());
        AppValidationException missing = assertThrows(
                AppValidationException.class,
                () -> service.broadcast(
                        broadcast(NotificationType.GENERAL, null,
                                NotificationTargetType.SINGLE_HOUSEHOLD, List.of(8L), null),
                        accountant
                )
        );
        assertTrue(missing.getErrors().containsKey("householdIds"));

        when(householdRepository.findByIdInAndDeletedAtIsNull(List.of(4L)))
                .thenReturn(List.of(household(4, "INACTIVE")));
        HouseholdInactiveException inactive = assertThrows(
                HouseholdInactiveException.class,
                () -> service.broadcast(
                        broadcast(NotificationType.GENERAL, null,
                                NotificationTargetType.SINGLE_HOUSEHOLD, List.of(4L), null),
                        accountant
                )
        );
        assertEquals(4L, inactive.getHouseholdId());

        when(householdRepository.findByStatusAndDeletedAtIsNullOrderByHouseholdCodeAsc("ACTIVE"))
                .thenReturn(List.of());
        assertThrows(
                NoTargetHouseholdsException.class,
                () -> service.broadcast(
                        broadcast(NotificationType.GENERAL, null,
                                NotificationTargetType.ALL_HOUSEHOLDS, null, null),
                        accountant
                )
        );
    }
}
