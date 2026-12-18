package com.example.bluemoon.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateDonationCampaignRequest(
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
