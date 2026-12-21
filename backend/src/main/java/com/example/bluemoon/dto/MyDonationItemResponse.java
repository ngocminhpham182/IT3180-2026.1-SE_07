package com.example.bluemoon.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MyDonationItemResponse(
        Long id,
        Long campaignId,
        String campaignTitle,
        BigDecimal amount,
        LocalDate donationDate,
        String note
) {
}
