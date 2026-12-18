package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.NotificationPriority;
import com.example.bluemoon.model.enums.NotificationType;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record ResidentNotificationResponse(
        Long id,
        NotificationType type,
        NotificationPriority priority,
        String title,
        String content,
        BigDecimal amountDue,
        LocalDate dueDate,
        @JsonProperty("isRead") boolean read,
        Instant readAt,
        Instant sentAt
) {
}
