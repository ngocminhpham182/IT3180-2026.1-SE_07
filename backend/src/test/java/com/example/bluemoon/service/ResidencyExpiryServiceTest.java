package com.example.bluemoon.service;

import com.example.bluemoon.config.TimeConfig;
import com.example.bluemoon.model.Resident;
import com.example.bluemoon.model.ResidentMovement;
import com.example.bluemoon.model.enums.MovementType;
import com.example.bluemoon.model.enums.ResidencyStatus;
import com.example.bluemoon.repository.ResidentMovementRepository;
import com.example.bluemoon.repository.ResidentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResidencyExpiryServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 24);
    private static final LocalDate YESTERDAY = TODAY.minusDays(1);

    @Mock
    private ResidentRepository residentRepository;
    @Mock
    private ResidentMovementRepository residentMovementRepository;

    private ResidencyExpiryService service;

    @BeforeEach
    void setUp() {
        // 17:00 UTC ngày 23 = 00:00 ngày 24 giờ Việt Nam
        Clock clock = Clock.fixed(Instant.parse("2026-12-23T17:00:00Z"), TimeConfig.BUSINESS_ZONE);
        service = new ResidencyExpiryService(residentRepository, residentMovementRepository, clock);
    }

    @Test
    @DisplayName("[US-03] Hết hạn tạm vắng -> trở về đang cư trú")
    void expiredAbsence_returnsToResiding() {
        Resident resident = resident(ResidencyStatus.TEMPORARILY_ABSENT);
        when(residentRepository.findExpiredForUpdate(TODAY)).thenReturn(List.of(resident));

        assertEquals(1, service.endExpiredStatuses());

        assertEquals(ResidencyStatus.RESIDING, resident.getStatus());
        assertNull(resident.getStatusUntil());
        assertNull(resident.getMoveOutDate());
    }

    @Test
    @DisplayName("[US-06] Khách hết hạn tạm trú -> đã chuyển đi vào ngày cuối của thời hạn")
    void expiredGuest_movesOut() {
        Resident guest = resident(ResidencyStatus.TEMPORARY_RESIDENCE);
        when(residentRepository.findExpiredForUpdate(TODAY)).thenReturn(List.of(guest));
        latestMovement(true);

        service.endExpiredStatuses();

        assertEquals(ResidencyStatus.MOVED_OUT, guest.getStatus());
        assertEquals(YESTERDAY, guest.getMoveOutDate());
        assertNull(guest.getStatusUntil());
    }

    @Test
    @DisplayName("[US-03] Thành viên sẵn có của hộ hết hạn tạm trú -> vẫn đang cư trú, giữ vai trò chủ hộ")
    void expiredTemporaryResidenceOfMember_returnsToResiding() {
        Resident member = resident(ResidencyStatus.TEMPORARY_RESIDENCE);
        member.setHead(true);
        when(residentRepository.findExpiredForUpdate(TODAY)).thenReturn(List.of(member));
        latestMovement(false);

        service.endExpiredStatuses();

        assertEquals(ResidencyStatus.RESIDING, member.getStatus());
        assertTrue(member.isHead());
        assertNull(member.getMoveOutDate());
    }

    @Test
    @DisplayName("Ngày kết thúc vẫn còn hiệu lực; không có ngày kết thúc thì không hết hạn")
    void lastDayAndOpenEnded_areNotExpired() {
        Resident resident = resident(ResidencyStatus.TEMPORARILY_ABSENT);
        assertTrue(resident.isStatusExpired(TODAY));
        resident.setStatusUntil(TODAY);
        assertFalse(resident.isStatusExpired(TODAY));
        resident.setStatusUntil(null);
        assertFalse(resident.isStatusExpired(TODAY));
    }

    private static Resident resident(ResidencyStatus status) {
        return Resident.builder().id(5L).status(status).statusUntil(YESTERDAY).build();
    }

    private void latestMovement(boolean initial) {
        when(residentMovementRepository.findFirstByResident_IdOrderByEffectiveDateDescRecordedAtDescIdDesc(5L))
                .thenReturn(Optional.of(ResidentMovement.builder()
                        .movementType(MovementType.TEMPORARY_RESIDENCE).isInitial(initial).build()));
    }
}
