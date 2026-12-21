package com.example.bluemoon.dto;

import jakarta.validation.constraints.*;

public record UpdateHouseholdRequest(

        @NotBlank(message = "Mã hộ không được để trống")
        @Size(max = 30, message = "Mã hộ tối đa 30 ký tự")
        @Pattern(
                regexp = "^[A-Za-z0-9._-]+$",
                message = "Mã hộ chỉ được chứa chữ cái, chữ số, dấu chấm, gạch dưới và gạch ngang"
        )
        String householdCode,

        @NotNull(message = "Vui lòng chọn căn hộ")
        Long apartmentId

) {
}
