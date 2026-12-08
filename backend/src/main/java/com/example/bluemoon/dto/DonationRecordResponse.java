package com.example.bluemoon.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record DonationRecordResponse(
        Long id,
        Long campaignId,
        String campaignTitle,
        Long householdId,
        String householdCode,
        String apartmentNo,
        String donorName,
        BigDecimal amount,
        LocalDate donationDate,
        String note,
        RecordedBy recordedBy,
        Instant recordedAt
) {
    public record RecordedBy(
            Long id,
            String fullName
    ) {
    }
}
