package com.example.bluemoon.config;

import com.example.bluemoon.service.ResidencyExpiryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Cập nhật tình trạng cư trú khi tạm vắng / tạm trú hết hạn. Chạy lúc khởi động (bù thời gian máy chủ tắt)
 * và đầu mỗi giờ theo giờ Việt Nam; lần chạy 00:00 xử lý các khai báo vừa hết hạn, các lần sau là dự phòng.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "bluemoon.residency-expiry.enabled", havingValue = "true", matchIfMissing = true)
public class ResidencyExpiryScheduler implements ApplicationRunner {

    private final ResidencyExpiryService residencyExpiryService;

    @Override
    public void run(ApplicationArguments args) {
        try {
            endExpiredStatuses();
        } catch (Exception e) {
            // Không chặn khởi động; lần chạy theo lịch kế tiếp sẽ thử lại.
            log.warn("Không cập nhật được tạm vắng / tạm trú hết hạn khi khởi động", e);
        }
    }

    @Scheduled(cron = "${bluemoon.residency-expiry.cron:0 0 * * * *}", zone = "Asia/Ho_Chi_Minh")
    public void endExpiredStatuses() {
        int updated = residencyExpiryService.endExpiredStatuses();
        if (updated > 0) {
            log.info("Đã cập nhật tình trạng cư trú của {} nhân khẩu hết hạn tạm vắng / tạm trú.", updated);
        }
    }
}
