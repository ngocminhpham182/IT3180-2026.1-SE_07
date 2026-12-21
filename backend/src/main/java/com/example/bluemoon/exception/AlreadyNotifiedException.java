package com.example.bluemoon.exception;

import java.time.Instant;

/** US-24 AC4: kỳ thu đã được phát thông báo thu phí trước đó. */
public class AlreadyNotifiedException extends RuntimeException {

    private final Long billingPeriodId;
    private final Long batchId;
    private final Instant sentAt;

    public AlreadyNotifiedException(Long billingPeriodId, Long batchId, Instant sentAt) {
        super("Kỳ thu này đã được phát thông báo thu phí trước đó");
        this.billingPeriodId = billingPeriodId;
        this.batchId = batchId;
        this.sentAt = sentAt;
    }

    public Long getBillingPeriodId() {
        return billingPeriodId;
    }

    public Long getBatchId() {
        return batchId;
    }

    public Instant getSentAt() {
        return sentAt;
    }
}
