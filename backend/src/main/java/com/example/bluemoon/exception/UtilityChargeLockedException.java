package com.example.bluemoon.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/** US-29: khoản thu hộ đã phát sinh thanh toán nên không sửa/xóa được. */
public class UtilityChargeLockedException extends ApiBusinessException {

    public UtilityChargeLockedException(String message, Map<String, Object> details) {
        super(HttpStatus.CONFLICT, "UTILITY_CHARGE_LOCKED", message, details);
    }
}
