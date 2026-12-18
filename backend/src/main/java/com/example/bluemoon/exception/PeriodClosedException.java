package com.example.bluemoon.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/** US-29 AC3: kỳ thu đã đóng (kèm details billingPeriodId, closedAt). */
public class PeriodClosedException extends ApiBusinessException {

    public PeriodClosedException(String message, Map<String, Object> details) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "PERIOD_CLOSED", message, details);
    }
}
