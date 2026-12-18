package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.FeedbackStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** US-33: Ban quản trị phản hồi người gửi hoặc thêm ghi chú nội bộ, có thể kèm đổi trạng thái. */
public record FeedbackRespondRequest(
        @NotBlank(message = "Nội dung phản hồi không được để trống")
        @Size(max = 5000, message = "Nội dung phản hồi tối đa 5000 ký tự")
        String content,

        Boolean isInternal,

        FeedbackStatus newStatus
) {
}
