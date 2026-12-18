package com.example.bluemoon.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/** US-29 AC3: nhập khoản thu hộ vào kỳ thu chưa mở. */
public class PeriodNotOpenException extends ApiBusinessException {

    public PeriodNotOpenException(String message, Map<String, Object> details) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "PERIOD_NOT_OPEN", message, details);
    }
}
