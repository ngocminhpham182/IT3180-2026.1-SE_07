package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record MyPaymentItemResponse(
        Long receiptId,
        String receiptCode,
        LocalDate paymentDate,
        BigDecimal totalAmount,
        PaymentMethod paymentMethod,
        String note,
        String collectorName,
        List<DetailItem> details
) {
    public record DetailItem(
            String feeName,
            BigDecimal amountPaid
    ) {
    }
}
