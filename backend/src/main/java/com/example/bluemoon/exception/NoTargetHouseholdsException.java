package com.example.bluemoon.exception;

public class NoTargetHouseholdsException extends RuntimeException {

    public NoTargetHouseholdsException() {
        this("Không có hộ gia đình hợp lệ nào thuộc đối tượng đã chọn");
    }

    public NoTargetHouseholdsException(String message) {
        super(message);
    }
}
