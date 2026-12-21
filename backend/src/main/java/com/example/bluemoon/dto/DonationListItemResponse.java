package com.example.bluemoon.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DonationListItemResponse(
        Long id,
        String donorName,
        String householdCode,
        String apartmentNo,
        BigDecimal amount,
        LocalDate donationDate,
        String note,
        String recordedByName
) {
}
