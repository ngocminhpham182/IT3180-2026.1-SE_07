package com.example.bluemoon.config;

import com.example.bluemoon.service.MonthlyAutoBillingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Lịch chạy tự động lúc 00:00 ngày mùng 1 hàng tháng (giờ Việt Nam) để lập kỳ thu
 * cho mọi khoản thu bắt buộc hằng tháng đang áp dụng trong fee_category, lập phí gửi xe
 * và phát thông báo thu phí tới cư dân.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "bluemoon.auto-billing.enabled", havingValue = "true", matchIfMissing = true)
public class MonthlyAutoBillingScheduler {

    private final MonthlyAutoBillingService monthlyAutoBillingService;

    @Scheduled(cron = "${bluemoon.auto-billing.cron:0 0 0 1 * *}", zone = "Asia/Ho_Chi_Minh")
    public void runMonthlyBilling() {
        log.info("Bắt đầu tác vụ tự động lập kỳ thu và phát thông báo thu phí đầu tháng...");
        MonthlyAutoBillingService.AutoBillingResult result = monthlyAutoBillingService.runForCurrentMonth();
        log.info("Hoàn tất tác vụ đầu tháng: periodCode={}, periodCreated={}, receivablesGenerated={}, notificationsSent={}",
                result.periodCode(),
                result.periodCreated(),
                result.receivablesGenerated(),
                result.notificationsSent());
    }
}
