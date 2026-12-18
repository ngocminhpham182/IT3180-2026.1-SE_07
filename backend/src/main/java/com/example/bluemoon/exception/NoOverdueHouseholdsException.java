package com.example.bluemoon.exception;

/** US-25 AC3: không có hộ nào còn nợ/quá hạn để nhắc. */
public class NoOverdueHouseholdsException extends RuntimeException {

    private final Long billingPeriodId;

    public NoOverdueHouseholdsException(Long billingPeriodId) {
        super("Không có hộ nào quá hạn hoặc còn nợ phí cần nhắc");
        this.billingPeriodId = billingPeriodId;
    }

    public Long getBillingPeriodId() {
        return billingPeriodId;
    }
}
