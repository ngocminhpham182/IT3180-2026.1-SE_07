package com.example.bluemoon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** US-36: lý do hủy biên bản giao nhận lập sai. */
public record CancelHandoverRequest(
        @NotBlank(message = "Vui lòng nhập lý do hủy biên bản")
        @Size(max = 500, message = "Lý do hủy tối đa 500 ký tự")
        String reason
) {
}
