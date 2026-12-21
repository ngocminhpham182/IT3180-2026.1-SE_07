package com.example.bluemoon.dto;

/** Hộ không nhận được thông báo trong một đợt gửi (FAILED hoặc SKIPPED). */
public record HouseholdDeliveryIssue(
        Long householdId,
        String householdCode,
        String apartmentNo,
        String reason,
        String detail
) {
}
