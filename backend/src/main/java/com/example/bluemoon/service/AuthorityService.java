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
import com.example.bluemoon.model.enums.ResidencyStatus;
import com.example.bluemoon.repository.HouseholdRepository;
import com.example.bluemoon.repository.ResidentMovementRepository;
import com.example.bluemoon.repository.ResidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AuthorityService {

    private final ResidentRepository residentRepository;
    private final HouseholdRepository householdRepository;
    private final ResidentMovementRepository residentMovementRepository;

    @Transactional(readOnly = true)
    public AuthorityVerifyResponse verify(String rawKeyword, AuthoritySearchType searchType) {
        String keyword = rawKeyword == null ? "" : rawKeyword.trim();
        if (keyword.length() < 2 || keyword.length() > 100) {
            throw new AppValidationException(
                    "Từ khóa tra cứu phải từ 2 đến 100 ký tự",
                    Map.of("keyword", "Từ khóa tra cứu phải từ 2 đến 100 ký tự")
            );
        }

        List<Resident> matchedResidents = Collections.emptyList();
        List<Household> matchedHouseholds = Collections.emptyList();

        if (searchType == null) {
            matchedResidents = residentRepository.searchAuthorityResidentsAuto(keyword);
            matchedHouseholds = householdRepository.searchAuthorityHouseholdsAuto(keyword);
        } else {
            switch (searchType) {
                case IDENTITY_NUMBER -> matchedResidents = residentRepository.searchAuthorityByIdentityNumber(keyword);
                case FULL_NAME -> matchedResidents = residentRepository.searchAuthorityByFullName(keyword);
                case HOUSEHOLD_CODE -> matchedHouseholds = householdRepository.searchAuthorityByHouseholdCode(keyword);
                case APARTMENT_NO -> matchedHouseholds = householdRepository.searchAuthorityByApartmentNo(keyword);
            }
        }

        Map<Long, String> headNameCache = new HashMap<>();
        List<AuthorityVerifyResponse.ResidentMatch> residentMatches = matchedResidents.stream()
                .map(r -> toResidentMatch(r, headNameCache))
                .toList();

        List<AuthorityVerifyResponse.HouseholdMatch> householdMatches = matchedHouseholds.stream()
                .limit(50)
                .map(this::toHouseholdMatch)
                .toList();

        int totalMatches = residentMatches.size() + householdMatches.size();
        return new AuthorityVerifyResponse(totalMatches, residentMatches, householdMatches);
    }

    @Transactional(readOnly = true)
    public AuthorityHouseholdResponse getHousehold(Long id) {
        Household household = householdRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hộ gia đình không tồn tại"));

        List<Resident> activeResidents = household.getResidents().stream()
                .filter(r -> r.getDeletedAt() == null)
                .sorted(Comparator
                        .comparing(Resident::isHead).reversed()
                        .thenComparing(Resident::getDateOfBirth, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Resident::getId))
                .toList();

        AuthorityHouseholdResponse.HeadDetail headDetail = activeResidents.stream()
                .filter(Resident::isHead)
                .findFirst()
                .map(h -> new AuthorityHouseholdResponse.HeadDetail(
                        h.getId(),
                        h.getFullName(),
                        h.getDateOfBirth(),
                        h.getGender(),
                        h.getIdentityNumber(),
                        h.getPhone(),
                        h.getStatus()
                ))
                .orElse(null);

        List<AuthorityHouseholdResponse.ResidentItem> residentItems = activeResidents.stream()
                .map(r -> new AuthorityHouseholdResponse.ResidentItem(
                        r.getId(),
                        r.getFullName(),
                        r.getDateOfBirth(),
                        r.getGender(),
                        r.getIdentityNumber(),
                        r.getRelationshipToHead(),
                        r.isHead(),
                        r.getStatus(),
                        r.getStatusUntil()
                ))
                .toList();

        return new AuthorityHouseholdResponse(
                household.getId(),
                household.getHouseholdCode(),
                household.getApartmentNo(),
                household.getFloor(),
                household.getArea(),
                household.getStatus(),
                headDetail,
                residentItems
        );
    }

    @Transactional(readOnly = true)
    public AuthorityResidentResponse getResident(Long id) {
        Resident resident = residentRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nhân khẩu không tồn tại"));

        Household h = resident.getHousehold();
        AuthorityResidentResponse.HouseholdBrief householdBrief = (h != null)
                ? new AuthorityResidentResponse.HouseholdBrief(h.getId(), h.getHouseholdCode(), h.getApartmentNo())
                : null;

        List<ResidentMovement> movements = residentMovementRepository
                .findByResident_IdOrderByEffectiveDateDescRecordedAtDescIdDesc(resident.getId());

        List<AuthorityResidentResponse.MovementItem> movementItems = movements.stream()
                .map(m -> new AuthorityResidentResponse.MovementItem(
                        m.getId(),
                        m.getMovementType(),
                        m.getEffectiveDate(),
                        m.getStartDate(),
                        m.getEndDate(),
                        m.getNote(),
                        m.getRecordedAt()
                ))
                .toList();

        return new AuthorityResidentResponse(
                resident.getId(),
                resident.getFullName(),
                resident.getDateOfBirth(),
                resident.getGender(),
                resident.getIdentityNumber(),
                resident.getPhone(),
                resident.getRelationshipToHead(),
                resident.isHead(),
                resident.getStatus(),
                resident.getStatusUntil(),
                householdBrief,
                movementItems
        );
    }

    private AuthorityVerifyResponse.ResidentMatch toResidentMatch(
            Resident r,
            Map<Long, String> headNameCache
    ) {
        Household h = r.getHousehold();
        AuthorityVerifyResponse.HouseholdInfo householdInfo = null;
        if (h != null) {
            String headName = headNameCache.computeIfAbsent(h.getId(), hid ->
                    residentRepository.findByHouseholdIdAndHeadTrueAndDeletedAtIsNull(hid)
                            .map(Resident::getFullName)
                            .orElse(null)
            );
            householdInfo = new AuthorityVerifyResponse.HouseholdInfo(
                    h.getId(),
                    h.getHouseholdCode(),
                    h.getApartmentNo(),
                    h.getFloor(),
                    h.getStatus(),
                    headName
            );
        }

        long movementsCount = residentMovementRepository.countByResident_IdAndIsInitialFalse(r.getId());

        return new AuthorityVerifyResponse.ResidentMatch(
                r.getId(),
                r.getFullName(),
                r.getDateOfBirth(),
                r.getGender(),
                r.getIdentityNumber(),
                r.getPhone(),
                r.getStatus(),
                r.isHead(),
                r.getRelationshipToHead(),
                r.getStatusUntil(),
                householdInfo,
                r.getMoveInDate(),
                movementsCount
        );
    }

    private AuthorityVerifyResponse.HouseholdMatch toHouseholdMatch(Household h) {
        List<Resident> activeResidents = h.getResidents().stream()
                .filter(r -> r.getDeletedAt() == null)
                .toList();

        AuthorityVerifyResponse.HeadBrief headBrief = activeResidents.stream()
                .filter(Resident::isHead)
                .findFirst()
                .map(head -> new AuthorityVerifyResponse.HeadBrief(
                        head.getId(),
                        head.getFullName(),
                        head.getIdentityNumber(),
                        head.getPhone()
                ))
                .orElse(null);

        int residentCount = (int) activeResidents.stream()
                .filter(r -> r.getStatus() != ResidencyStatus.MOVED_OUT
                        && r.getStatus() != ResidencyStatus.DECEASED)
                .count();
        int presentCount = (int) activeResidents.stream()
                .filter(r -> r.getStatus() == ResidencyStatus.RESIDING
                        || r.getStatus() == ResidencyStatus.TEMPORARY_RESIDENCE)
                .count();

        return new AuthorityVerifyResponse.HouseholdMatch(
                h.getId(),
                h.getHouseholdCode(),
                h.getApartmentNo(),
                h.getFloor(),
                h.getStatus(),
                headBrief,
                residentCount,
                presentCount
        );
    }
}
