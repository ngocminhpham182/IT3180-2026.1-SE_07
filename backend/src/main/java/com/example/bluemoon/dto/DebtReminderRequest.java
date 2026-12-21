package com.example.bluemoon.dto;

import jakarta.validation.constraints.Size;

public record DebtReminderRequest(
        // Mặc định true: chỉ nhắc các hộ đã quá hạn.
        Boolean overdueOnly,

        @Size(max = 1000, message = "Lời nhắn tối đa 1000 ký tự")
        String customMessage
) {
}
