package com.example.bluemoon.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateDonationCampaignRequest(
        @NotBlank(message = "Mã đợt vận động không được để trống")
        @Size(min = 2, max = 30, message = "Mã đợt vận động phải từ 2 đến 30 ký tự")
        @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "Mã đợt vận động chỉ được chứa chữ cái, số và dấu gạch dưới")
        String code,

        @NotBlank(message = "Tên đợt vận động không được để trống")
        @Size(min = 3, max = 200, message = "Tên đợt vận động phải từ 3 đến 200 ký tự")
        String title,

        @Size(max = 2000, message = "Mô tả không được vượt quá 2000 ký tự")
        String description,

        @DecimalMin(value = "0", message = "Số tiền mục tiêu phải lớn hơn hoặc bằng 0")
        BigDecimal targetAmount,

        @NotNull(message = "Ngày bắt đầu không được để trống")
        LocalDate startDate,

        @NotNull(message = "Ngày kết thúc không được để trống")
        LocalDate endDate
) {
}
