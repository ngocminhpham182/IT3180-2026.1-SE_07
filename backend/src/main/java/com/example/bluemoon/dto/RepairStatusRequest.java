package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.RepairStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** US-32: đổi trạng thái xử lý yêu cầu sửa chữa; {@code note} bắt buộc khi từ chối. */
public record RepairStatusRequest(
        @NotNull(message = "Vui lòng chọn trạng thái")
        RepairStatus status,
        @Size(max = 1000, message = "Ghi chú tối đa 1000 ký tự")
        String note
) {
}
