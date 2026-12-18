package com.example.bluemoon.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/**
 * Lỗi nghiệp vụ trả về theo khuôn ApiErrorResponse với HTTP status, mã lỗi và details tùy ý.
 * Các lỗi của US-29, 33, 34, 35, 36, 37 kế thừa lớp này để GlobalExceptionHandler xử lý chung.
 */
public class ApiBusinessException extends RuntimeException {

    private final HttpStatus status;
    private final String code;
    private final transient Map<String, Object> details;

    public ApiBusinessException(HttpStatus status, String code, String message, Map<String, Object> details) {
        super(message);
        this.status = status;
        this.code = code;
        this.details = details;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public Map<String, Object> getDetails() {
        return details;
    }
}
