package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.NotificationBatchStatus;
import com.example.bluemoon.model.enums.NotificationPriority;
import com.example.bluemoon.model.enums.NotificationTargetType;
import com.example.bluemoon.model.enums.NotificationType;

import java.time.Instant;
import java.util.List;

/** Kết quả/chi tiết một đợt gửi thông báo (NotificationBatchDetailResponse trong API Contract). */
public record NotificationBatchResponse(
        Long batchId,
        NotificationType type,
        NotificationPriority priority,
        String title,
        String content,
        NotificationTargetType targetType,
        Long billingPeriodId,
        String billingPeriodCode,
        NotificationBatchStatus status,
        int totalTargets,
        int sentCount,
        int failedCount,
        int skippedCount,
        long readCount,
        List<HouseholdDeliveryIssue> failedHouseholds,
        List<HouseholdDeliveryIssue> skippedHouseholds,
        String createdByName,
        Instant createdAt
) {
}
