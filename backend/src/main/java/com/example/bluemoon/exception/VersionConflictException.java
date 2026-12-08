package com.example.bluemoon.exception;

import lombok.Getter;

import java.util.LinkedHashMap;
import java.util.Map;

@Getter
public class VersionConflictException extends RuntimeException {

    private final Long receivableId;
    private final Long currentVersion;
    private final Long expectedVersion;

    public VersionConflictException(Long receivableId, Long currentVersion, Long expectedVersion) {
        super("Dữ liệu khoản thu đã bị thay đổi bởi người khác. Vui lòng tải lại trang.");
        this.receivableId = receivableId;
        this.currentVersion = currentVersion;
        this.expectedVersion = expectedVersion;
    }

    public Map<String, Object> toDetails() {
        Map<String, Object> details = new LinkedHashMap<>();
        if (receivableId != null) {
            details.put("receivableId", receivableId);
        }
        if (currentVersion != null) {
            details.put("currentVersion", currentVersion);
        }
        if (expectedVersion != null) {
            details.put("expectedVersion", expectedVersion);
        }
        return details.isEmpty() ? null : details;
    }
}
