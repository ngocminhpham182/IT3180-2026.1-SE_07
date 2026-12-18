package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record PaymentReceiptListItemResponse(
        Long id,
        Long receiptId,
        String receiptCode,
        HouseholdSummary household,
        BigDecimal totalAmount,
        PaymentMethod paymentMethod,
        LocalDate paymentDate,
        String note,
        String createdByName,
        String collectorName,
        Instant createdAt
) {
    public record HouseholdSummary(
            Long id,
            String householdCode,
            String apartmentNo,
            String headFullName
    ) {
    }
}
