package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.DonationCampaignStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record DonationCampaignDetailResponse(
        Long id,
        String code,
        String title,
        String description,
        BigDecimal targetAmount,
        BigDecimal totalCollected,
        long donorCount,
        double completionRate,
        LocalDate startDate,
        LocalDate endDate,
        DonationCampaignStatus status,
        String createdByName,
        Instant createdAt
) {
}
