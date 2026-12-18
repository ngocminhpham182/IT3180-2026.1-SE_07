package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.Gender;
import com.example.bluemoon.model.enums.MovementType;
import com.example.bluemoon.model.enums.ResidencyStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record AuthorityResidentResponse(
        Long id,
        String fullName,
        LocalDate dateOfBirth,
        Gender gender,
        String identityNumber,
        String phone,
        String relationshipToHead,
        boolean isHead,
        ResidencyStatus residencyStatus,
        LocalDate statusUntil,
        HouseholdBrief household,
        List<MovementItem> movements
) {
    public record HouseholdBrief(
            Long id,
            String householdCode,
            String apartmentNo
    ) {
    }

    public record MovementItem(
            Long id,
            MovementType movementType,
            LocalDate effectiveDate,
            LocalDate startDate,
            LocalDate endDate,
            String note,
            Instant recordedAt
    ) {
    }
}
