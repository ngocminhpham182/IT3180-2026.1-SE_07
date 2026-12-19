package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.VehicleType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** US-30: cư dân đăng ký gửi xe cho hộ của mình. Xe đạp không bắt buộc biển số. */
public record CreateVehicleRequest(
        @NotNull(message = "Vui lòng chọn loại xe")
        VehicleType vehicleType,
        @Size(max = 20, message = "Biển số tối đa 20 ký tự")
        String licensePlate,
        @Size(max = 100, message = "Nhãn hiệu tối đa 100 ký tự")
        String brand,
        @Size(max = 50, message = "Màu xe tối đa 50 ký tự")
        String color,
        @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
        String note
) {
}
