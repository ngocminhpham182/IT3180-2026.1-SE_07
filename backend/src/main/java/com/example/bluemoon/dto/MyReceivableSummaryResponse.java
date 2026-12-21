package com.example.bluemoon.dto;

import java.math.BigDecimal;

public record MyReceivableSummaryResponse(
        String householdCode,
        String apartmentNo,
        BigDecimal totalCurrentPeriodDue,
        BigDecimal totalCurrentPeriodPaid,
        BigDecimal currentPeriodOutstanding,
        BigDecimal totalOverdueDebt,
        BigDecimal totalPayableAmount
) {
}
