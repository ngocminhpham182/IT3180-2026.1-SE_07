package com.example.bluemoon.dto;


import java.math.BigDecimal;

public record FeeGenerationSummary(
        Long feeCategoryId,
        String feeCode,
        String feeName,
        long receivableCount,
        BigDecimal totalAmount,
        /* true: số tiền phải nhập theo kỳ (điện, nước, internet), hệ thống không tự tính được */
        boolean inputRequired
) {}

