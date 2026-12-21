package com.example.bluemoon.service.notification;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

/** Định dạng nội dung thông báo và diễn giải mã lý do gửi lỗi. */
public final class NotificationTexts {

    public static final String REASON_MISSING_CONTACT = "MISSING_CONTACT";
    public static final String REASON_DELIVERY_CHANNEL_ERROR = "DELIVERY_CHANNEL_ERROR";

    private static final Map<String, String> REASON_DETAILS = Map.of(
            REASON_MISSING_CONTACT, "Hộ chưa có tài khoản cư dân hoặc thông tin liên hệ",
            REASON_DELIVERY_CHANNEL_ERROR, "Lỗi kết nối kênh gửi thông báo"
    );

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private NotificationTexts() {
    }

    public static String reasonDetail(String reason) {
        return reason == null ? null : REASON_DETAILS.getOrDefault(reason, reason);
    }

    /** 850000 -> "850.000 VND". */
    public static String money(BigDecimal amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.ROOT);
        symbols.setGroupingSeparator('.');
        DecimalFormat format = new DecimalFormat("#,##0", symbols);
        return format.format(amount.setScale(0, RoundingMode.HALF_UP)) + " VND";
    }

    public static String date(LocalDate date) {
        return date == null ? "—" : DATE.format(date);
    }

    public static String withCustomMessage(String content, String customMessage) {
        if (customMessage == null || customMessage.isBlank()) {
            return content;
        }
        return content + "\n\n" + customMessage.trim();
    }
}
