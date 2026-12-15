package com.example.bluemoon.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateApartmentRequest(

        @NotBlank(message = "Số căn hộ không được để trống")
        @Size(max = 20, message = "Số căn hộ tối đa 20 ký tự")
        @Pattern(
                regexp = "^[a-zA-Z0-9._-]+$",
                message = "Số căn hộ chỉ được chứa chữ, số, dấu chấm, gạch dưới và gạch ngang"
        )
        String apartmentNo,

        @Min(value = 1, message = "Tầng phải từ 1 đến 60")
        @Max(value = 60, message = "Tầng phải từ 1 đến 60")
        Short floor,

        @NotNull(message = "Diện tích không được để trống")
        @DecimalMin(value = "0", inclusive = false, message = "Diện tích phải lớn hơn 0")
        @DecimalMax(value = "1000", message = "Diện tích không được vượt quá 1000")
        @Digits(integer = 8, fraction = 2, message = "Diện tích tối đa có 2 chữ số thập phân")
        BigDecimal area

) {
}
