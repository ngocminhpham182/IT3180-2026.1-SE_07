package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.VehicleStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * US-30 AC4: Ban quản trị / Kế toán duyệt, từ chối hoặc ngừng đăng ký gửi xe.
 * {@code reason} bắt buộc khi từ chối; {@code parkingSlot} là chỗ để xe được xếp khi duyệt.
 */
public record VehicleReviewRequest(
        @NotNull(message = "Vui lòng chọn trạng thái")
        VehicleStatus status,
        @Size(max = 30, message = "Chỗ để xe tối đa 30 ký tự")
        String parkingSlot,
        @Size(max = 500, message = "Lý do tối đa 500 ký tự")
        String reason
) {
}
