package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.Gender;
import com.example.bluemoon.model.enums.ResidencyStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record AuthorityHouseholdResponse(
        Long id,
        String householdCode,
        String apartmentNo,
        Short floor,
        BigDecimal area,
        String status,
        HeadDetail head,
        List<ResidentItem> residents
) {
    public record HeadDetail(
            Long id,
            String fullName,
            LocalDate dateOfBirth,
            Gender gender,
            String identityNumber,
            String phone,
            ResidencyStatus residencyStatus
    ) {
    }

    public record ResidentItem(
            Long id,
            String fullName,
            LocalDate dateOfBirth,
            Gender gender,
            String identityNumber,
            String relationshipToHead,
            boolean isHead,
            ResidencyStatus residencyStatus,
            LocalDate statusUntil
    ) {
    }
}
