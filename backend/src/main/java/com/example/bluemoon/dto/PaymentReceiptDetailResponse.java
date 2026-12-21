package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record PaymentReceiptDetailResponse(
        Long id,
        String receiptCode,
        HouseholdSummary household,
        BigDecimal totalAmount,
        PaymentMethod paymentMethod,
        LocalDate paymentDate,
        String note,
        String createdByName,
        Instant createdAt,
        List<DetailItem> details
) {
    public record HouseholdSummary(
            Long id,
            String householdCode,
            String apartmentNo,
            String headFullName
    ) {
    }

    public record DetailItem(
            Long receivableId,
            String feeName,
            String billingPeriodName,
            BigDecimal amountPaid
    ) {
    }
}
