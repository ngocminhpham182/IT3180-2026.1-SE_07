package com.example.bluemoon.service;

import com.example.bluemoon.dto.*;
import com.example.bluemoon.exception.DuplicateException;
import com.example.bluemoon.exception.HouseholdDuplicateException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.Apartment;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.Household;
import com.example.bluemoon.model.Resident;
import com.example.bluemoon.model.enums.Gender;
import com.example.bluemoon.repository.ApartmentRepository;
import com.example.bluemoon.repository.HouseholdRepository;
import com.example.bluemoon.repository.ResidentMovementRepository;
import com.example.bluemoon.repository.ResidentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApartmentAndHouseholdServiceTest {

    @Mock
    private ApartmentRepository apartmentRepository;
    @Mock
    private HouseholdRepository householdRepository;
    @Mock
    private ResidentRepository residentRepository;
    @Mock
    private ResidentMovementRepository movementRepository;

    @InjectMocks
    private ApartmentService apartmentService;

    @InjectMocks
    private HouseholdService householdService;

    @Test
    void createApartment_success_normalizesApartmentNo() {
        when(apartmentRepository.existsByApartmentNo("A101")).thenReturn(false);
        when(apartmentRepository.saveAndFlush(any(Apartment.class))).thenAnswer(inv -> {
            Apartment a = inv.getArgument(0);
            a.setId(10L);
            return a;
        });

        ApartmentResponse res = apartmentService.createApartment(
                new CreateApartmentRequest(" a101 ", (short) 1, new BigDecimal("75.50"))
        );

        assertEquals(10L, res.id());
        assertEquals("A101", res.apartmentNo());
        assertEquals((short) 1, res.floor());
        assertEquals(new BigDecimal("75.50"), res.area());
        assertFalse(res.occupied());
    }

    @Test
    void createApartment_duplicate_throwsDuplicateException() {
        when(apartmentRepository.existsByApartmentNo("A101")).thenReturn(true);

        DuplicateException ex = assertThrows(
                DuplicateException.class,
                () -> apartmentService.createApartment(
                        new CreateApartmentRequest("A101", (short) 1, new BigDecimal("75.50"))
                )
        );
        assertEquals("apartmentNo", ex.getField());
    }

    @Test
    void updateApartment_success_updatesFields() {
        Apartment apt = Apartment.builder()
                .id(10L)
                .apartmentNo("A101")
                .floor((short) 1)
                .area(new BigDecimal("75.50"))
                .build();
        when(apartmentRepository.findById(10L)).thenReturn(Optional.of(apt));
        when(apartmentRepository.existsByApartmentNoAndIdNot("A102", 10L)).thenReturn(false);
        when(householdRepository.findFirstByApartment_Id(10L)).thenReturn(Optional.empty());

        ApartmentResponse res = apartmentService.updateApartment(
                10L,
                new UpdateApartmentRequest("a102", (short) 2, new BigDecimal("80.00"))
        );

        assertEquals("A102", res.apartmentNo());
        assertEquals((short) 2, res.floor());
        assertEquals(new BigDecimal("80.00"), res.area());
    }

    @Test
    void createHousehold_linksExistingApartment() {
        Apartment apt = Apartment.builder()
                .id(10L)
                .apartmentNo("A101")
                .floor((short) 1)
                .area(new BigDecimal("75.50"))
                .build();
        when(apartmentRepository.findById(10L)).thenReturn(Optional.of(apt));
        when(householdRepository.existsByHouseholdCode("H001")).thenReturn(false);
        when(householdRepository.existsByApartment_Id(10L)).thenReturn(false);
        when(householdRepository.saveAndFlush(any(Household.class))).thenAnswer(inv -> {
            Household h = inv.getArgument(0);
            h.setId(1L);
            return h;
        });
        when(residentRepository.saveAndFlush(any(Resident.class))).thenAnswer(inv -> {
            Resident r = inv.getArgument(0);
            r.setId(100L);
            return r;
        });

        CreateHouseholdRequest req = new CreateHouseholdRequest(
                "h001",
                10L,
                new CreateHouseholdRequest.HeadRequest(
                        "Nguyễn Văn An",
                        LocalDate.of(1985, 5, 10),
                        Gender.MALE,
                        null,
                        "0901234567"
                )
        );

        HouseholdResponse res = householdService.createHousehold(req, new AppUser());

        assertEquals(1L, res.id());
        assertEquals("H001", res.householdCode());
        assertEquals(10L, res.apartmentId());
        assertEquals("A101", res.apartmentNo());
        assertEquals((short) 1, res.floor());
        assertEquals(new BigDecimal("75.50"), res.area());
        assertNotNull(res.head());
        assertEquals("Nguyễn Văn An", res.head().fullName());
    }

    @Test
    void createHousehold_missingApartment_throwsNotFound() {
        when(apartmentRepository.findById(99L)).thenReturn(Optional.empty());

        CreateHouseholdRequest req = new CreateHouseholdRequest(
                "H001",
                99L,
                new CreateHouseholdRequest.HeadRequest(
                        "Nguyễn Văn An",
                        LocalDate.of(1985, 5, 10),
                        Gender.MALE,
                        null,
                        null
                )
        );

        assertThrows(ResourceNotFoundException.class, () -> householdService.createHousehold(req, new AppUser()));
    }

    @Test
    void createHousehold_occupiedApartment_throwsDuplicate() {
        Apartment apt = Apartment.builder().id(10L).apartmentNo("A101").build();
        when(apartmentRepository.findById(10L)).thenReturn(Optional.of(apt));
        when(householdRepository.existsByHouseholdCode("H002")).thenReturn(false);
        when(householdRepository.existsByApartment_Id(10L)).thenReturn(true);

        CreateHouseholdRequest req = new CreateHouseholdRequest(
                "H002",
                10L,
                new CreateHouseholdRequest.HeadRequest(
                        "Trần Văn Bình",
                        LocalDate.of(1990, 1, 1),
                        Gender.MALE,
                        null,
                        null
                )
        );

        HouseholdDuplicateException ex = assertThrows(
                HouseholdDuplicateException.class,
                () -> householdService.createHousehold(req, new AppUser())
        );
        assertTrue(ex.getErrors().containsKey("apartmentId"));
    }

    @Test
    void updateHousehold_relinksToNewApartment() {
        Apartment oldApt = Apartment.builder().id(10L).apartmentNo("A101").floor((short) 1).area(new BigDecimal("70")).build();
        Apartment newApt = Apartment.builder().id(20L).apartmentNo("B202").floor((short) 2).area(new BigDecimal("90")).build();
        Household h = Household.builder().id(1L).householdCode("H001").apartment(oldApt).status("ACTIVE").build();

        when(householdRepository.findByIdWithDetails(1L)).thenReturn(Optional.of(h));
        when(apartmentRepository.findById(20L)).thenReturn(Optional.of(newApt));
        when(householdRepository.existsByHouseholdCodeAndIdNot("H001", 1L)).thenReturn(false);
        when(householdRepository.existsByApartment_IdAndIdNot(20L, 1L)).thenReturn(false);

        HouseholdResponse res = householdService.updateHousehold(1L, new UpdateHouseholdRequest("H001", 20L));

        assertEquals(20L, res.apartmentId());
        assertEquals("B202", res.apartmentNo());
        assertEquals((short) 2, res.floor());
        assertEquals(new BigDecimal("90"), res.area());
    }
}
