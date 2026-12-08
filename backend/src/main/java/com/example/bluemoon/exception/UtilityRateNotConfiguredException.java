package com.example.bluemoon.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/** US-29: chưa cấu hình loại dịch vụ thu hộ. */
public class UtilityRateNotConfiguredException extends ApiBusinessException {

    public UtilityRateNotConfiguredException(String message, Map<String, Object> details) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "UTILITY_RATE_NOT_CONFIGURED", message, details);
    }
}
