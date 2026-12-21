package com.example.bluemoon.service;

import com.example.bluemoon.dto.AuthorityHouseholdResponse;
import com.example.bluemoon.dto.AuthorityResidentResponse;
import com.example.bluemoon.dto.AuthorityVerifyResponse;
import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.Household;
import com.example.bluemoon.model.Resident;
import com.example.bluemoon.model.ResidentMovement;
import com.example.bluemoon.model.enums.AuthoritySearchType;
import com.example.bluemoon.model.enums.Gender;
import com.example.bluemoon.model.enums.MovementType;
import com.example.bluemoon.model.enums.ResidencyStatus;
import com.example.bluemoon.repository.HouseholdRepository;
import com.example.bluemoon.repository.ResidentMovementRepository;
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
class AuthorityServiceTest {

    @Mock
    private ResidentRepository residentRepository;
    @Mock
    private HouseholdRepository householdRepository;
    @Mock
    private ResidentMovementRepository residentMovementRepository;

    @InjectMocks
    private AuthorityService authorityService;

    @Test
    void verify_shortKeyword_throwsValidation() {
        assertThrows(AppValidationException.class, () -> authorityService.verify("a", null));
        assertThrows(AppValidationException.class, () -> authorityService.verify("   ", null));
    }

    @Test
    void verify_byIdentityNumber_returnsMatchingResident() {
        Household h = Household.builder()
                .id(3L).householdCode("H003").apartmentNo("A302").floor((short) 3).status("ACTIVE").build();
        Resident head = Resident.builder().id(10L).fullName("Nguyễn Văn An").head(true).household(h).build();
        Resident r = Resident.builder()
                .id(15L).fullName("Nguyễn Văn Tuấn").dateOfBirth(LocalDate.of(1992, 5, 14))
                .gender(Gender.MALE).identityNumber("001092008899").phone("0987654321")
                .status(ResidencyStatus.RESIDING).head(false).relationshipToHead("Con")
                .household(h).moveInDate(LocalDate.of(2024, 2, 1)).build();

        when(residentRepository.searchAuthorityByIdentityNumber("001092008899")).thenReturn(List.of(r));
        when(residentRepository.findByHouseholdIdAndHeadTrueAndDeletedAtIsNull(3L)).thenReturn(Optional.of(head));
        when(residentMovementRepository.countByResident_IdAndIsInitialFalse(15L)).thenReturn(2L);

        AuthorityVerifyResponse res = authorityService.verify("001092008899", AuthoritySearchType.IDENTITY_NUMBER);

        assertEquals(1, res.totalMatches());
        assertEquals(1, res.residents().size());
        assertTrue(res.households().isEmpty());
        assertEquals("Nguyễn Văn An", res.residents().get(0).household().headFullName());
        assertEquals(2L, res.residents().get(0).historyMovementsCount());
    }

    @Test
    void getHousehold_notFound_throws404() {
        when(householdRepository.findByIdAndDeletedAtIsNull(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> authorityService.getHousehold(99L));
    }

    @Test
    void getHousehold_success_returnsHeadAndResidents() {
        Household h = Household.builder()
                .id(3L).householdCode("H003").apartmentNo("A302").floor((short) 3)
                .area(new BigDecimal("85.50")).status("ACTIVE").build();
        Resident head = Resident.builder()
                .id(10L).fullName("Nguyễn Văn An").dateOfBirth(LocalDate.of(1968, 8, 15))
                .gender(Gender.MALE).identityNumber("001068001122").phone("0912345678")
                .head(true).relationshipToHead("Chủ hộ").status(ResidencyStatus.RESIDING).household(h).build();
        h.setResidents(List.of(head));

        when(householdRepository.findByIdAndDeletedAtIsNull(3L)).thenReturn(Optional.of(h));

        AuthorityHouseholdResponse res = authorityService.getHousehold(3L);
        assertEquals("H003", res.householdCode());
        assertNotNull(res.head());
        assertEquals("Nguyễn Văn An", res.head().fullName());
        assertEquals(1, res.residents().size());
    }

    @Test
    void getResident_success_returnsMovements() {
        Household h = Household.builder().id(3L).householdCode("H003").apartmentNo("A302").build();
        Resident r = Resident.builder()
                .id(15L).fullName("Nguyễn Văn Tuấn").dateOfBirth(LocalDate.of(1992, 5, 14))
                .gender(Gender.MALE).identityNumber("001092008899").status(ResidencyStatus.TEMPORARILY_ABSENT)
                .statusUntil(LocalDate.of(2026, 12, 31)).household(h).build();
        ResidentMovement m = ResidentMovement.builder()
                .id(45L).resident(r).movementType(MovementType.TEMPORARY_ABSENCE)
                .effectiveDate(LocalDate.of(2026, 6, 1)).startDate(LocalDate.of(2026, 6, 1))
                .endDate(LocalDate.of(2026, 12, 31)).note("Học tập").recordedAt(Instant.now()).build();

        when(residentRepository.findByIdAndDeletedAtIsNull(15L)).thenReturn(Optional.of(r));
        when(residentMovementRepository.findByResident_IdOrderByEffectiveDateDescRecordedAtDescIdDesc(15L))
                .thenReturn(List.of(m));

        AuthorityResidentResponse res = authorityService.getResident(15L);
        assertEquals("Nguyễn Văn Tuấn", res.fullName());
        assertEquals(1, res.movements().size());
        assertEquals(MovementType.TEMPORARY_ABSENCE, res.movements().get(0).movementType());
    }
}
