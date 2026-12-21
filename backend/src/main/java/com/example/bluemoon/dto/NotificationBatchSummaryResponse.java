package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.NotificationBatchStatus;
import com.example.bluemoon.model.enums.NotificationPriority;
import com.example.bluemoon.model.enums.NotificationTargetType;
import com.example.bluemoon.model.enums.NotificationType;

import java.time.Instant;

public record NotificationBatchSummaryResponse(
        Long batchId,
        NotificationType type,
        NotificationPriority priority,
        String title,
        NotificationTargetType targetType,
        Long billingPeriodId,
        String billingPeriodCode,
        NotificationBatchStatus status,
        int totalTargets,
        int sentCount,
        int failedCount,
        int skippedCount,
        String createdByName,
        Instant createdAt
) {
}
