package com.example.bluemoon.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/** US-33: vượt số góp ý cho phép trong ngày. */
public class FeedbackLimitExceededException extends ApiBusinessException {

    public FeedbackLimitExceededException(String message, Map<String, Object> details) {
        super(HttpStatus.TOO_MANY_REQUESTS, "FEEDBACK_LIMIT_EXCEEDED", message, details);
    }
}
