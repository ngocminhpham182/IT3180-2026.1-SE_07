package com.example.bluemoon.dto;

import java.math.BigDecimal;

public record PeriodDebtSummaryResponse(
        Long billingPeriodId,
        String billingPeriodCode,
        String billingPeriodName,
        int totalHouseholds,
        int paidHouseholdsCount,
        int partiallyPaidHouseholdsCount,
        int unpaidHouseholdsCount,
        int overdueHouseholdsCount,
        BigDecimal totalAmountDue,
        BigDecimal totalAmountPaid,
        BigDecimal totalOutstandingAmount,
        double completionRate
) {
}
