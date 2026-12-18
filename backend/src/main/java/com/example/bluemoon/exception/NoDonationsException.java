package com.example.bluemoon.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/** US-36 AC3: đợt vận động chưa có khoản đóng góp nào. */
public class NoDonationsException extends ApiBusinessException {

    public NoDonationsException(String message, Map<String, Object> details) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "NO_DONATIONS", message, details);
    }
}
