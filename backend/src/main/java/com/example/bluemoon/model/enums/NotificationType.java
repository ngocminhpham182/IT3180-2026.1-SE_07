package com.example.bluemoon.model.enums;

public enum NotificationType {
    FEE_NOTICE,
    DEBT_REMINDER,
    MAINTENANCE,
    UTILITY,
    SECURITY,
    GENERAL;

    /** Loại do Ban quản trị tự soạn qua POST /notifications/broadcast (US-26). */
    public boolean isBroadcastType() {
        return this != FEE_NOTICE && this != DEBT_REMINDER;
    }
}
