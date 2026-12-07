package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.NotificationPriority;
import com.example.bluemoon.model.enums.NotificationTargetType;
import com.example.bluemoon.model.enums.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BroadcastNotificationRequest(

        @NotNull(message = "Vui lòng chọn loại thông báo")
        NotificationType type,

        NotificationPriority priority,

        @NotBlank(message = "Tiêu đề không được để trống")
        @Size(max = 200, message = "Tiêu đề tối đa 200 ký tự")
        String title,

        @NotBlank(message = "Nội dung thông báo không được để trống")
        @Size(max = 5000, message = "Nội dung tối đa 5000 ký tự")
        String content,

        @NotNull(message = "Vui lòng chọn đối tượng nhận")
        NotificationTargetType targetType,

        List<Long> householdIds,

        List<Integer> floors
) {
}
