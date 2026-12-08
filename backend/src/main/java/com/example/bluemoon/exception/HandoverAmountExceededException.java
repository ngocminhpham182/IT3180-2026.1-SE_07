package com.example.bluemoon.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/** US-36: số tiền giao nhận vượt số còn lại chưa giao. */
public class HandoverAmountExceededException extends ApiBusinessException {

    public HandoverAmountExceededException(String message, Map<String, Object> details) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "HANDOVER_AMOUNT_EXCEEDED", message, details);
    }
}
