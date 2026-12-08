package com.example.bluemoon.service;

import com.example.bluemoon.dto.*;
import com.example.bluemoon.exception.AppValidationException;
import com.example.bluemoon.exception.CampaignClosedException;
import com.example.bluemoon.exception.DuplicateException;
import com.example.bluemoon.exception.ResourceNotFoundException;
import com.example.bluemoon.model.*;
import com.example.bluemoon.model.enums.DonationCampaignStatus;
import com.example.bluemoon.repository.DonationCampaignRepository;
import com.example.bluemoon.repository.DonationRecordRepository;
import com.example.bluemoon.repository.HouseholdRepository;
import com.example.bluemoon.repository.ResidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DonationCampaignService {

    private static final ZoneId VIETNAM_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final DonationCampaignRepository donationCampaignRepository;
    private final DonationRecordRepository donationRecordRepository;
    private final HouseholdRepository householdRepository;
    private final ResidentRepository residentRepository;
    private final MeFinanceService meFinanceService;

    @Transactional
    public DonationCampaignResponse create(CreateDonationCampaignRequest request, AppUser currentUser) {
        validateDateRange(request.startDate(), request.endDate());

        String code = request.code().trim().toUpperCase(Locale.ROOT);
        if (donationCampaignRepository.existsByCode(code)) {
            throw new DuplicateException("code", "Mã đợt vận động đã tồn tại");
        }

        BigDecimal targetAmount = request.targetAmount() != null
                ? request.targetAmount().setScale(0, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        DonationCampaign campaign = DonationCampaign.builder()
                .code(code)
                .title(request.title().trim())
                .description(request.description() != null && !request.description().isBlank()
                        ? request.description().trim()
                        : null)
                .targetAmount(targetAmount)
                .startDate(request.startDate())
                .endDate(request.endDate())
                .status(DonationCampaignStatus.OPEN)
                .createdBy(currentUser)
                .build();

        DonationCampaign saved = donationCampaignRepository.save(campaign);
        return toCampaignResponse(saved, BigDecimal.ZERO, 0L);
    }

    @Transactional(readOnly = true)
    public PageResponse<DonationCampaignResponse> list(
            String statusFilter,
            String keyword,
            int page,
            int size
    ) {
        DonationCampaignStatus status = parseStatusFilter(statusFilter);
        String cleanKeyword = keyword == null ? "" : keyword.trim();
        PageRequest pageable = PageRequest.of(page - 1, size);

        Page<DonationCampaign> campaignPage = donationCampaignRepository.searchCampaigns(
                status,
                cleanKeyword,
                pageable
        );

        List<Long> ids = campaignPage.getContent().stream().map(DonationCampaign::getId).toList();
        Map<Long, DonationRecordRepository.CampaignStatsProjection> statsMap = new HashMap<>();
        if (!ids.isEmpty()) {
            for (DonationRecordRepository.CampaignStatsProjection s : donationRecordRepository.getStatsByCampaignIds(ids)) {
                statsMap.put(s.getCampaignId(), s);
            }
        }

        List<DonationCampaignResponse> content = campaignPage.getContent().stream()
                .map(c -> {
                    DonationRecordRepository.CampaignStatsProjection stats = statsMap.get(c.getId());
                    BigDecimal totalCollected = stats != null ? stats.getTotalCollected() : BigDecimal.ZERO;
                    long donorCount = stats != null ? stats.getDonorCount() : 0L;
                    return toCampaignResponse(c, totalCollected, donorCount);
                })
                .toList();

        return new PageResponse<>(
                content,
                campaignPage.getNumber() + 1,
                campaignPage.getSize(),
                campaignPage.getTotalElements(),
                campaignPage.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public DonationCampaignDetailResponse getById(Long id) {
        DonationCampaign campaign = donationCampaignRepository.findByIdWithCreator(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đợt vận động"));

        DonationRecordRepository.CampaignStatsProjection stats = donationRecordRepository.getStatsByCampaignId(id);
        BigDecimal totalCollected = stats != null && stats.getTotalCollected() != null
                ? stats.getTotalCollected()
                : BigDecimal.ZERO;
        long donorCount = stats != null && stats.getDonorCount() != null
                ? stats.getDonorCount()
                : 0L;

        double completionRate = 0.0;
        if (campaign.getTargetAmount() != null && campaign.getTargetAmount().compareTo(BigDecimal.ZERO) > 0) {
            completionRate = totalCollected
                    .multiply(BigDecimal.valueOf(100))
                    .divide(campaign.getTargetAmount(), 1, RoundingMode.HALF_UP)
                    .doubleValue();
        }

        return new DonationCampaignDetailResponse(
                campaign.getId(),
                campaign.getCode(),
                campaign.getTitle(),
                campaign.getDescription(),
                campaign.getTargetAmount(),
                totalCollected,
                donorCount,
                completionRate,
                campaign.getStartDate(),
                campaign.getEndDate(),
                campaign.getStatus(),
                campaign.getCreatedBy() != null ? campaign.getCreatedBy().getFullName() : null,
                campaign.getCreatedAt()
        );
    }

    @Transactional
    public DonationCampaignResponse update(Long id, UpdateDonationCampaignRequest request) {
        validateDateRange(request.startDate(), request.endDate());

        DonationCampaign campaign = donationCampaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đợt vận động"));

        campaign.setTitle(request.title().trim());
        campaign.setDescription(request.description() != null && !request.description().isBlank()
                ? request.description().trim()
                : null);
        campaign.setTargetAmount(request.targetAmount() != null
                ? request.targetAmount().setScale(0, RoundingMode.HALF_UP)
                : BigDecimal.ZERO);
        campaign.setStartDate(request.startDate());
        campaign.setEndDate(request.endDate());

        DonationCampaign saved = donationCampaignRepository.save(campaign);
        DonationRecordRepository.CampaignStatsProjection stats = donationRecordRepository.getStatsByCampaignId(id);
        BigDecimal totalCollected = stats != null && stats.getTotalCollected() != null ? stats.getTotalCollected() : BigDecimal.ZERO;
        long donorCount = stats != null && stats.getDonorCount() != null ? stats.getDonorCount() : 0L;

        return toCampaignResponse(saved, totalCollected, donorCount);
    }

    @Transactional
    public DonationCampaignResponse updateStatus(Long id, UpdateDonationCampaignStatusRequest request) {
        DonationCampaign campaign = donationCampaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đợt vận động"));

        campaign.setStatus(request.status());
        DonationCampaign saved = donationCampaignRepository.save(campaign);

        DonationRecordRepository.CampaignStatsProjection stats = donationRecordRepository.getStatsByCampaignId(id);
        BigDecimal totalCollected = stats != null && stats.getTotalCollected() != null ? stats.getTotalCollected() : BigDecimal.ZERO;
        long donorCount = stats != null && stats.getDonorCount() != null ? stats.getDonorCount() : 0L;

        return toCampaignResponse(saved, totalCollected, donorCount);
    }

    @Transactional
    public DonationRecordResponse recordDonation(Long campaignId, RecordDonationRequest request, AppUser currentUser) {
        LocalDate today = LocalDate.now(VIETNAM_ZONE);
        if (request.donationDate().isAfter(today)) {
            throw new AppValidationException(
                    "Ngày đóng góp không được ở tương lai",
                    Map.of("donationDate", "Ngày đóng góp không được lớn hơn ngày hiện tại")
            );
        }

        DonationCampaign campaign = donationCampaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đợt vận động"));

        if (campaign.getStatus() == DonationCampaignStatus.CLOSED || today.isAfter(campaign.getEndDate())) {
            throw new CampaignClosedException(campaign.getId(), "CLOSED", campaign.getEndDate());
        }

        Household household = null;
        if (request.householdId() != null) {
            household = householdRepository.findByIdAndDeletedAtIsNull(request.householdId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hộ gia đình"));
        }

        Resident resident = null;
        if (request.residentId() != null) {
            resident = residentRepository.findByIdAndDeletedAtIsNull(request.residentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân khẩu"));
            if (household != null && !resident.getHousehold().getId().equals(household.getId())) {
                throw new AppValidationException(
                        "Nhân khẩu không thuộc hộ gia đình đã chọn",
                        Map.of("residentId", "Nhân khẩu không thuộc hộ gia đình đã chọn")
                );
            }
        }

        BigDecimal amount = request.amount().setScale(0, RoundingMode.HALF_UP);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new AppValidationException(
                    "Số tiền đóng góp phải lớn hơn 0",
                    Map.of("amount", "Số tiền đóng góp phải lớn hơn 0")
            );
        }

        DonationRecord record = DonationRecord.builder()
                .campaign(campaign)
                .household(household)
                .resident(resident)
                .donorName(request.donorName().trim())
                .amount(amount)
                .donationDate(request.donationDate())
                .note(request.note() != null && !request.note().isBlank() ? request.note().trim() : null)
                .recordedBy(currentUser)
                .build();

        DonationRecord saved = donationRecordRepository.save(record);

        return new DonationRecordResponse(
                saved.getId(),
                campaign.getId(),
                campaign.getTitle(),
                household != null ? household.getId() : null,
                household != null ? household.getHouseholdCode() : null,
                household != null ? household.getApartmentNo() : null,
                saved.getDonorName(),
                saved.getAmount(),
                saved.getDonationDate(),
                saved.getNote(),
                new DonationRecordResponse.RecordedBy(currentUser.getId(), currentUser.getFullName()),
                saved.getRecordedAt()
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<DonationListItemResponse> getDonations(
            Long campaignId,
            Long householdId,
            String keyword,
            int page,
            int size
    ) {
        if (!donationCampaignRepository.existsById(campaignId)) {
            throw new ResourceNotFoundException("Không tìm thấy đợt vận động");
        }

        String cleanKeyword = keyword == null ? "" : keyword.trim();
        PageRequest pageable = PageRequest.of(page - 1, size);

        Page<DonationRecord> recordPage = donationRecordRepository.searchByCampaign(
                campaignId,
                householdId,
                cleanKeyword,
                pageable
        );

        List<DonationListItemResponse> content = recordPage.getContent().stream()
                .map(d -> new DonationListItemResponse(
                        d.getId(),
                        d.getDonorName(),
                        d.getHousehold() != null ? d.getHousehold().getHouseholdCode() : null,
                        d.getHousehold() != null ? d.getHousehold().getApartmentNo() : null,
                        d.getAmount(),
                        d.getDonationDate(),
                        d.getNote(),
                        d.getRecordedBy() != null ? d.getRecordedBy().getFullName() : null
                ))
                .toList();

        return new PageResponse<>(
                content,
                recordPage.getNumber() + 1,
                recordPage.getSize(),
                recordPage.getTotalElements(),
                recordPage.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<MyDonationItemResponse> getMyDonations(
            AppUser currentUser,
            int page,
            int size
    ) {
        Household household = meFinanceService.resolveLinkedHousehold(currentUser);
        PageRequest pageable = PageRequest.of(page - 1, size);

        Page<DonationRecord> recordPage = donationRecordRepository.findByHouseholdId(
                household.getId(),
                pageable
        );

        List<MyDonationItemResponse> content = recordPage.getContent().stream()
                .map(d -> new MyDonationItemResponse(
                        d.getId(),
                        d.getCampaign().getId(),
                        d.getCampaign().getTitle(),
                        d.getAmount(),
                        d.getDonationDate(),
                        d.getNote()
                ))
                .toList();

        return new PageResponse<>(
                content,
                recordPage.getNumber() + 1,
                recordPage.getSize(),
                recordPage.getTotalElements(),
                recordPage.getTotalPages()
        );
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new AppValidationException(
                    "Dữ liệu không hợp lệ",
                    Map.of("endDate", "Ngày kết thúc không được sớm hơn ngày bắt đầu")
            );
        }
    }

    private DonationCampaignStatus parseStatusFilter(String statusFilter) {
        if (statusFilter == null || statusFilter.isBlank() || "ALL".equalsIgnoreCase(statusFilter.trim())) {
            return null;
        }
        try {
            return DonationCampaignStatus.valueOf(statusFilter.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new AppValidationException(
                    "Trạng thái lọc không hợp lệ",
                    Map.of("status", "Trạng thái phải là OPEN, CLOSED hoặc ALL")
            );
        }
    }

    private DonationCampaignResponse toCampaignResponse(
            DonationCampaign c,
            BigDecimal totalCollected,
            long donorCount
    ) {
        return new DonationCampaignResponse(
                c.getId(),
                c.getCode(),
                c.getTitle(),
                c.getDescription(),
                c.getTargetAmount(),
                totalCollected,
                donorCount,
                c.getStartDate(),
                c.getEndDate(),
                c.getStatus(),
                c.getCreatedAt()
        );
    }
}
