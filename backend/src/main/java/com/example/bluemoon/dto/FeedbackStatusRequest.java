package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.FeedbackStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** US-33: đổi trạng thái xử lý góp ý; {@code reason} bắt buộc khi từ chối. */
public record FeedbackStatusRequest(
        @NotNull(message = "Vui lòng chọn trạng thái")
        FeedbackStatus status,

        @Size(max = 5000, message = "Lý do tối đa 5000 ký tự")
        String reason
) {
}
