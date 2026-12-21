package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.NotificationDeliveryStatus;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record NotificationDeliveryItemResponse(
        Long id,
        Long householdId,
        String householdCode,
        String apartmentNo,
        NotificationDeliveryStatus deliveryStatus,
        String failureReason,
        String failureDetail,
        @JsonProperty("isRead") boolean read,
        Instant readAt,
        Instant sentAt
) {
}
