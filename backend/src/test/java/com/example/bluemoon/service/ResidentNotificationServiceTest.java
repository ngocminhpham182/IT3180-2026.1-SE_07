package com.example.bluemoon.service;

import com.example.bluemoon.dto.MarkAllReadResponse;
import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.dto.ResidentNotificationResponse;
import com.example.bluemoon.exception.ForbiddenException;
import com.example.bluemoon.exception.ResidentLinkRequiredException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.Household;
import com.example.bluemoon.model.HouseholdNotification;
import com.example.bluemoon.model.Resident;
import com.example.bluemoon.model.enums.NotificationDeliveryStatus;
import com.example.bluemoon.model.enums.NotificationPriority;
import com.example.bluemoon.model.enums.NotificationType;
import com.example.bluemoon.repository.HouseholdNotificationRepository;
import com.example.bluemoon.repository.ResidentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ResidentNotificationServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-03T06:00:00Z");

    @Mock
    private HouseholdNotificationRepository householdNotificationRepository;
    @Mock
    private ResidentRepository residentRepository;

    private ResidentNotificationService service;
    private AppUser resident;

    @BeforeEach
    void setUp() {
        service = new ResidentNotificationService(
                householdNotificationRepository,
                new CurrentHouseholdResolver(residentRepository),
                Clock.fixed(NOW, ZoneId.of("Asia/Ho_Chi_Minh"))
        );

        Household household = Household.builder().id(1L).householdCode("H001").build();
        resident = AppUser.builder().id(20L).username("cudan").residentId(2L).build();
        when(residentRepository.findByIdAndDeletedAtIsNull(2L)).thenReturn(Optional.of(
                Resident.builder().id(2L).household(household).build()
        ));
        when(householdNotificationRepository.save(any(HouseholdNotification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private HouseholdNotification notification(
            long id,
            long householdId,
            NotificationDeliveryStatus status
    ) {
        HouseholdNotification n = HouseholdNotification.builder()
                .id(id)
                .household(Household.builder().id(householdId).build())
                .type(NotificationType.FEE_NOTICE)
                .priority(NotificationPriority.IMPORTANT)
                .title("Thông báo thu phí kỳ tháng 11/2026")
                .content("Tổng số tiền cần đóng là 850.000 VND.")
                .deliveryStatus(status)
                .sentAt(NOW.minusSeconds(60))
                .build();
        when(householdNotificationRepository.findById(id)).thenReturn(Optional.of(n));
        return n;
    }

    @Test
    @DisplayName("US-27 AC1/AC2: trả danh sách phân trang, rỗng khi chưa có thông báo")
    @SuppressWarnings("unchecked")
    void list_mapsPage() {
        HouseholdNotification n = notification(301, 1, NotificationDeliveryStatus.SENT);
        when(householdNotificationRepository.findAll(
                any(Specification.class), any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of(n)));

        PageResponse<ResidentNotificationResponse> page =
                service.list(resident, true, null, false, 1, 20);

        assertEquals(1, page.totalElements());
        assertEquals(301L, page.content().get(0).id());
        assertFalse(page.content().get(0).read());

        when(householdNotificationRepository.findAll(
                any(Specification.class), any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of()));
        assertEquals(0, service.list(resident, true, null, false, 1, 20).totalElements());
    }

    @Test
    @DisplayName("US-27 AC3: không xem được thông báo của hộ khác")
    void get_otherHouseholdForbidden() {
        notification(302, 99, NotificationDeliveryStatus.SENT);

        assertThrows(ForbiddenException.class, () -> service.get(resident, 302L));
        assertThrows(ForbiddenException.class, () -> service.markRead(resident, 302L));
    }

    @Test
    @DisplayName("US-27: thông báo không tồn tại hoặc chưa gửi thành công trả NOT_FOUND")
    void get_notFound() {
        when(householdNotificationRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.get(resident, 404L));

        notification(303, 1, NotificationDeliveryStatus.SKIPPED);
        assertThrows(ResourceNotFoundException.class, () -> service.get(resident, 303L));
    }

    @Test
    @DisplayName("US-27: đánh dấu đã đọc một thông báo và tất cả thông báo")
    void markRead() {
        HouseholdNotification n = notification(301, 1, NotificationDeliveryStatus.SENT);

        ResidentNotificationResponse response = service.markRead(resident, 301L);

        assertTrue(response.read());
        assertEquals(NOW, response.readAt());
        assertTrue(n.isRead());

        // Đọc lại không ghi đè thời điểm đọc.
        service.markRead(resident, 301L);
        verify(householdNotificationRepository, times(1)).save(any());

        when(householdNotificationRepository.markAllRead(1L, NOW)).thenReturn(5);
        MarkAllReadResponse all = service.markAllRead(resident);
        assertEquals(5, all.updatedCount());
    }

    @Test
    @DisplayName("US-27: tài khoản chưa liên kết hộ trả RESIDENT_LINK_REQUIRED")
    void list_residentLinkRequired() {
        AppUser unlinked = AppUser.builder().id(21L).username("moi").build();

        assertThrows(
                ResidentLinkRequiredException.class,
                () -> service.list(unlinked, true, null, false, 1, 20)
        );
    }
}
