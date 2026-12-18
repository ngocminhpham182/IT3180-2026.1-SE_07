package com.example.bluemoon.exception;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.Map;

@Getter
public class ReceivableAlreadyPaidException extends RuntimeException {

    private final Long receivableId;
    private final BigDecimal paidAmount;

    public ReceivableAlreadyPaidException(Long receivableId, BigDecimal paidAmount) {
        super("Khoản phải thu đã được nộp đủ trước đó");
        this.receivableId = receivableId;
        this.paidAmount = paidAmount;
    }

    public Map<String, Object> toDetails() {
        return Map.of(
                "receivableId", receivableId,
                "paidAmount", paidAmount,
                "outstandingAmount", 0
        );
    }
}
