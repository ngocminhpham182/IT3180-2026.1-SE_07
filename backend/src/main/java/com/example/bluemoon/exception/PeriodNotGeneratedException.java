package com.example.bluemoon.exception;

public class PeriodNotGeneratedException extends RuntimeException {

    private final Long billingPeriodId;

    public PeriodNotGeneratedException() {
        super("Chưa lập danh sách khoản thu nên không thể đóng kỳ");
        this.billingPeriodId = null;
    }

    public PeriodNotGeneratedException(String message, Long billingPeriodId) {
        super(message);
        this.billingPeriodId = billingPeriodId;
    }

    public Long getBillingPeriodId() {
        return billingPeriodId;
    }
}
