package com.example.bluemoon.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.LinkedHashMap;
import java.util.Map;

/** Dữ liệu đã bị người khác cập nhật (optimistic locking). */
@Getter
public class VersionConflictException extends ApiBusinessException {

    private final Long receivableId;
    private final Long currentVersion;
    private final Long expectedVersion;

    /** Xung đột phiên bản của khoản phải thu (thu tiền mặt). */
    public VersionConflictException(Long receivableId, Long currentVersion, Long expectedVersion) {
        super(
                HttpStatus.CONFLICT,
                "VERSION_CONFLICT",
                "Dữ liệu khoản thu đã bị thay đổi bởi người khác. Vui lòng tải lại trang.",
                receivableDetails(receivableId, currentVersion, expectedVersion)
        );
        this.receivableId = receivableId;
        this.currentVersion = currentVersion;
        this.expectedVersion = expectedVersion;
    }

    /** Xung đột phiên bản với thông điệp và details tùy ý (khoản thu hộ...). */
    public VersionConflictException(String message, Map<String, Object> details) {
        super(HttpStatus.CONFLICT, "VERSION_CONFLICT", message, details);
        this.receivableId = null;
        this.currentVersion = null;
        this.expectedVersion = null;
    }

    public Map<String, Object> toDetails() {
        return getDetails();
    }

    private static Map<String, Object> receivableDetails(Long receivableId, Long currentVersion, Long expectedVersion) {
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
