package com.example.bluemoon.dto;

import java.time.Instant;

public record BankPaymentConfigResponse(
        Long id,
        String bankCode,
        String bankName,
        String accountNumber,
        String accountHolder,
        String qrImageUrl,
        String syntaxTemplate,
        Instant updatedAt,
        String updatedByName
) {
}
