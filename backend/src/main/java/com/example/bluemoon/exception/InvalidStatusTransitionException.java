package com.example.bluemoon.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/** US-33, US-36: chuyển trạng thái không hợp lệ. */
public class InvalidStatusTransitionException extends ApiBusinessException {

    public InvalidStatusTransitionException(String message, Map<String, Object> details) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "INVALID_STATUS_TRANSITION", message, details);
    }
}
