package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record HouseholdDebtItemResponse(
        Long householdId,
        String householdCode,
        String apartmentNo,
        String headFullName,
        String phone,
        BigDecimal totalDue,
        BigDecimal totalPaid,
        BigDecimal outstandingAmount,
        PaymentStatus status,
        int receivablesCount,
        LocalDate earliestDueDate,
        boolean isOverdue
) {
}
