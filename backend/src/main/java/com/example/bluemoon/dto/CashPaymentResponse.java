package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.PaymentMethod;
import com.example.bluemoon.model.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record CashPaymentResponse(
        Long receiptId,
        String receiptCode,
        Long householdId,
        String householdCode,
        String apartmentNo,
        BigDecimal totalAmount,
        LocalDate paymentDate,
        PaymentMethod paymentMethod,
        RecordedBy recordedBy,
        Instant createdAt,
        List<ItemResult> items
) {
    public record RecordedBy(
            Long id,
            String fullName
    ) {
    }

    public record ItemResult(
            Long receivableId,
            String feeName,
            BigDecimal amountDue,
            BigDecimal paidAmount,
            BigDecimal outstandingAmount,
            PaymentStatus status,
            Long newVersion
    ) {
    }
}
