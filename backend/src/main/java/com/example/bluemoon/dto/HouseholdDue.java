package com.example.bluemoon.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Tổng hợp các khoản bắt buộc của một hộ trong một kỳ thu. */
public record HouseholdDue(
        Long householdId,
        String householdCode,
        String apartmentNo,
        BigDecimal totalAmountDue,
        BigDecimal outstandingAmount,
        BigDecimal overdueAmount,
        LocalDate dueDate
) {
    public boolean hasOutstanding() {
        return outstandingAmount.signum() > 0;
    }

    public boolean isOverdue() {
        return overdueAmount.signum() > 0;
    }
}
