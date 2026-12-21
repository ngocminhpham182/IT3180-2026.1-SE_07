package com.example.bluemoon.model.enums;

/** US-30: loại phương tiện gửi; mỗi loại ứng với một biểu phí gửi xe ở cấu hình thu hộ (US-29). */
public enum VehicleType {
    MOTORBIKE,
    CAR,
    BICYCLE;

    /** Mã dịch vụ tương ứng trong {@code utility_rate}. */
    public String rateServiceType() {
        return "PARKING_" + name();
    }
}
