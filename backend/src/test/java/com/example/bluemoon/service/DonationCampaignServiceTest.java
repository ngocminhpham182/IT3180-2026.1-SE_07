package com.example.bluemoon.service;

import com.example.bluemoon.dto.CreateDonationCampaignRequest;
import com.example.bluemoon.dto.DonationCampaignResponse;
import com.example.bluemoon.dto.DonationRecordResponse;
import com.example.bluemoon.dto.RecordDonationRequest;
import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.exception.CampaignClosedException;
import com.example.bluemoon.exception.DuplicateException;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.DonationCampaign;
import com.example.bluemoon.model.DonationRecord;
import com.example.bluemoon.model.Household;
import com.example.bluemoon.model.enums.DonationCampaignStatus;
import com.example.bluemoon.repository.DonationCampaignRepository;
import com.example.bluemoon.repository.DonationRecordRepository;
import com.example.bluemoon.repository.HouseholdRepository;
import com.example.bluemoon.repository.ResidentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DonationCampaignServiceTest {

    @Mock
    private DonationCampaignRepository donationCampaignRepository;
    @Mock
    private DonationRecordRepository donationRecordRepository;
    @Mock
    private HouseholdRepository householdRepository;
    @Mock
    private ResidentRepository residentRepository;
    @Mock
    private MeFinanceService meFinanceService;

    @InjectMocks
    private DonationCampaignService donationCampaignService;

    private AppUser bqt() {
        return AppUser.builder().id(1L).username("bqt").fullName("Nguyễn Văn BQT").build();
    }

    @Test
    void create_invalidDateRange_throwsValidation() {
        CreateDonationCampaignRequest req = new CreateDonationCampaignRequest(
                "QUY_2026", "Quỹ 2026", null, new BigDecimal("1000000"),
                LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 10)
        );
        assertThrows(AppValidationException.class, () -> donationCampaignService.create(req, bqt()));
    }

    @Test
    void create_duplicateCode_throwsDuplicate() {
        when(donationCampaignRepository.existsByCode("QUY_2026")).thenReturn(true);
        CreateDonationCampaignRequest req = new CreateDonationCampaignRequest(
                "QUY_2026", "Quỹ 2026", null, new BigDecimal("1000000"),
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 20)
        );
        assertThrows(DuplicateException.class, () -> donationCampaignService.create(req, bqt()));
    }

    @Test
    void create_success() {
        when(donationCampaignRepository.existsByCode("QUY_2026")).thenReturn(false);
        when(donationCampaignRepository.save(any(DonationCampaign.class))).thenAnswer(inv -> {
            DonationCampaign c = inv.getArgument(0);
            c.setId(10L);
            c.setCreatedAt(Instant.now());
            return c;
        });

        CreateDonationCampaignRequest req = new CreateDonationCampaignRequest(
                "QUY_2026", "Quỹ 2026", "Mô tả", new BigDecimal("50000000"),
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 20)
        );

        DonationCampaignResponse res = donationCampaignService.create(req, bqt());
        assertEquals(10L, res.id());
        assertEquals(DonationCampaignStatus.OPEN, res.status());
        assertEquals(BigDecimal.ZERO, res.totalCollected());
    }

    @Test
    void recordDonation_closedCampaign_throwsCampaignClosed() {
        DonationCampaign c = DonationCampaign.builder()
                .id(10L).code("QUY_2026").title("Quỹ 2026")
                .startDate(LocalDate.of(2026, 11, 1)).endDate(LocalDate.of(2026, 12, 31))
                .status(DonationCampaignStatus.CLOSED).build();
        when(donationCampaignRepository.findById(10L)).thenReturn(Optional.of(c));

        RecordDonationRequest req = new RecordDonationRequest(
                1L, null, "Nguyễn Văn An", new BigDecimal("500000"),
                LocalDate.of(2026, 12, 1), "Ủng hộ"
        );

        assertThrows(CampaignClosedException.class, () -> donationCampaignService.recordDonation(10L, req, bqt()));
    }

    @Test
    void recordDonation_openCampaign_success() {
        DonationCampaign c = DonationCampaign.builder()
                .id(10L).code("QUY_2026").title("Quỹ 2026")
                .startDate(LocalDate.of(2026, 11, 1)).endDate(LocalDate.of(2026, 12, 31))
                .status(DonationCampaignStatus.OPEN).build();
        Household h = Household.builder().id(1L).householdCode("H001").apartmentNo("A101").build();

        when(donationCampaignRepository.findById(10L)).thenReturn(Optional.of(c));
        when(householdRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(h));
        when(donationRecordRepository.save(any(DonationRecord.class))).thenAnswer(inv -> {
            DonationRecord r = inv.getArgument(0);
            r.setId(1001L);
            r.setRecordedAt(Instant.now());
            return r;
        });

        RecordDonationRequest req = new RecordDonationRequest(
                1L, null, "Nguyễn Văn An", new BigDecimal("500000"),
                LocalDate.of(2026, 12, 1), "Ủng hộ"
        );

        DonationRecordResponse res = donationCampaignService.recordDonation(10L, req, bqt());
        assertEquals(1001L, res.id());
        assertEquals("H001", res.householdCode());
        assertEquals(new BigDecimal("500000"), res.amount());
    }
}
