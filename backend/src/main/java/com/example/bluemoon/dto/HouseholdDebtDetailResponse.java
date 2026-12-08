package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record HouseholdDebtDetailResponse(
        Long householdId,
        String householdCode,
        String apartmentNo,
        String headFullName,
        BigDecimal totalOutstanding,
        List<Item> items
) {
    public record Item(
            Long receivableId,
            String billingPeriodCode,
            String billingPeriodName,
            String feeCategoryName,
            BigDecimal amountDue,
            BigDecimal paidAmount,
            BigDecimal outstandingAmount,
            LocalDate dueDate,
            PaymentStatus status,
            boolean isOverdue,
            Long version
    ) {
    }
}
