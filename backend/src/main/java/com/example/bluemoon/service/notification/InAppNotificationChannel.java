package com.example.bluemoon.service.notification;

import com.example.bluemoon.model.HouseholdNotification;
import org.springframework.stereotype.Component;

/**
 * Kênh mặc định: thông báo trong ứng dụng. Bản ghi household_notification chính là
 * thông báo cư dân đọc qua GET /me/notifications, nên không cần gọi dịch vụ ngoài.
 * Khi tích hợp email/SMS/push, thay bean này bằng một NotificationChannel khác.
 */
@Component
public class InAppNotificationChannel implements NotificationChannel {

    @Override
    public void deliver(HouseholdNotification notification) {
        // Không làm gì: việc lưu bản ghi đã là "gửi" đối với kênh trong ứng dụng.
    }
}
