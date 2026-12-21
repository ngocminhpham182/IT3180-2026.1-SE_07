package com.example.bluemoon.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/** US-35, 36, 37: file xuất vượt số dòng tối đa. */
public class ReportTooLargeException extends ApiBusinessException {

    public ReportTooLargeException(String message, Map<String, Object> details) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "REPORT_TOO_LARGE", message, details);
    }
}
