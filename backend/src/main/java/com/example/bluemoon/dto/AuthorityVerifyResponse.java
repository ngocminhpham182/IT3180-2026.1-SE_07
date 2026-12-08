package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.Gender;
import com.example.bluemoon.model.enums.ResidencyStatus;

import java.time.LocalDate;
import java.util.List;

public record AuthorityVerifyResponse(
        int totalMatches,
        List<ResidentMatch> residents,
        List<HouseholdMatch> households
) {
    public record ResidentMatch(
            Long id,
            String fullName,
            LocalDate dateOfBirth,
            Gender gender,
            String identityNumber,
            String phone,
            ResidencyStatus residencyStatus,
            boolean isHead,
            String relationshipToHead,
            LocalDate statusUntil,
            HouseholdInfo household,
            LocalDate moveInDate,
            long historyMovementsCount
    ) {
    }

    public record HouseholdInfo(
            Long id,
            String householdCode,
            String apartmentNo,
            Short floor,
            String status,
            String headFullName
    ) {
    }

    public record HouseholdMatch(
            Long id,
            String householdCode,
            String apartmentNo,
            Short floor,
            String status,
            HeadBrief head,
            int residentCount,
            int presentCount
    ) {
    }

    public record HeadBrief(
            Long id,
            String fullName,
            String identityNumber,
            String phone
    ) {
    }
}
