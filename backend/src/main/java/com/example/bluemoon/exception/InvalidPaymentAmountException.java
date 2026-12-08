package com.example.bluemoon.exception;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.Map;

@Getter
public class InvalidPaymentAmountException extends RuntimeException {

    private final BigDecimal outstandingAmount;
    private final BigDecimal requestedAmount;

    public InvalidPaymentAmountException(BigDecimal outstandingAmount, BigDecimal requestedAmount) {
        super("Số tiền nộp vượt quá dư nợ còn lại");
        this.outstandingAmount = outstandingAmount;
        this.requestedAmount = requestedAmount;
    }

    public Map<String, Object> toDetails() {
        return Map.of(
                "outstandingAmount", outstandingAmount,
                "requestedAmount", requestedAmount
        );
    }
}
