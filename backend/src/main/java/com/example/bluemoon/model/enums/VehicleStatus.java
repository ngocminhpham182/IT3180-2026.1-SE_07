package com.example.bluemoon.model.enums;

/** US-30: vòng đời đăng ký gửi xe. Chỉ xe {@code ACTIVE} mới được tính phí. */
public enum VehicleStatus {
    PENDING,
    ACTIVE,
    REJECTED,
    CANCELLED
}
