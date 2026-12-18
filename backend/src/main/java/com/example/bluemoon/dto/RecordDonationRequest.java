package com.example.bluemoon.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecordDonationRequest(
        @Positive(message = "ID hộ gia đình không hợp lệ")
        Long householdId,

        @Positive(message = "ID nhân khẩu không hợp lệ")
        Long residentId,

        @NotBlank(message = "Tên người/hộ đóng góp không được để trống")
        @Size(max = 150, message = "Tên người/hộ đóng góp không được vượt quá 150 ký tự")
        String donorName,

        @NotNull(message = "Số tiền đóng góp không được để trống")
        @DecimalMin(value = "1", message = "Số tiền đóng góp phải lớn hơn 0")
        BigDecimal amount,

        @NotNull(message = "Ngày đóng góp không được để trống")
        LocalDate donationDate,

        @Size(max = 500, message = "Ghi chú không được vượt quá 500 ký tự")
        String note
) {
}
