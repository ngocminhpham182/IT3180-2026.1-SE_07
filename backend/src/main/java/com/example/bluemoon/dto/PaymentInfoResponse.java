package com.example.bluemoon.dto;

import java.math.BigDecimal;

/** US-21: thông tin chuyển khoản dành cho hộ của cư dân đang đăng nhập. */
public record PaymentInfoResponse(
        Long householdId,
        String householdCode,
        String apartmentNo,
        Long billingPeriodId,
        String billingPeriodCode,
        String billingPeriodName,
        boolean allPaid,
        BigDecimal outstandingAmount,
        BankInfo bankInfo,
        String transferSyntax,
        String note
) {
    public record BankInfo(
            String bankCode,
            String bankName,
            String accountNumber,
            String accountHolder,
            String qrImageUrl
    ) {
    }
}
