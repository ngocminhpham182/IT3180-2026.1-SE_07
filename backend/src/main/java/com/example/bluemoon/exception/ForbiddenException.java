package com.example.bluemoon.exception;

/** 403 FORBIDDEN kèm thông báo nghiệp vụ, ví dụ cư dân truy cập dữ liệu của hộ khác. */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
