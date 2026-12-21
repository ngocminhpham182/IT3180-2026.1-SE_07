package com.example.bluemoon.dto;

import jakarta.validation.constraints.Size;

public record FeeNoticeRequest(
        @Size(max = 1000, message = "Lời nhắn tối đa 1000 ký tự")
        String customMessage
) {
}
