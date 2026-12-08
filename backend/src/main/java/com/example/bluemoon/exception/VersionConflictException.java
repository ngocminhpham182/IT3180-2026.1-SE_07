package com.example.bluemoon.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/** Dữ liệu đã bị người khác cập nhật (optimistic locking). */
public class VersionConflictException extends ApiBusinessException {

    public VersionConflictException(String message, Map<String, Object> details) {
        super(HttpStatus.CONFLICT, "VERSION_CONFLICT", message, details);
    }
}
