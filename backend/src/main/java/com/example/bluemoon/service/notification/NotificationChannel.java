package com.example.bluemoon.service.notification;

import com.example.bluemoon.model.HouseholdNotification;

/**
 * Kênh chuyển thông báo tới một hộ. Ném {@link NotificationDeliveryException}
 * (hoặc RuntimeException bất kỳ) khi gửi lỗi; hộ đó sẽ được ghi nhận FAILED và có thể gửi lại.
 */
public interface NotificationChannel {

    void deliver(HouseholdNotification notification);
}
