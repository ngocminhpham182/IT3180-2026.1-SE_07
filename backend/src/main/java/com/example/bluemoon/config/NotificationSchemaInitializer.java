package com.example.bluemoon.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Tạo các partial index mà JPA không khai báo được (xem docs/Script_create_database.md).
 * Bảng do Hibernate (ddl-auto=update) hoặc script SQL tạo trước đó.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationSchemaInitializer implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        try {
            // US-24 AC4: mỗi kỳ thu chỉ có một đợt thông báo thu phí.
            jdbcTemplate.execute("""
                    CREATE UNIQUE INDEX IF NOT EXISTS uq_notif_batch_fee_period
                        ON notification_batch (billing_period_id)
                        WHERE type = 'FEE_NOTICE' AND billing_period_id IS NOT NULL
                    """);
            jdbcTemplate.execute("""
                    CREATE INDEX IF NOT EXISTS idx_hn_household_unread
                        ON household_notification (household_id, is_read)
                        WHERE delivery_status = 'SENT'
                    """);
        } catch (Exception e) {
            log.warn("Could not create notification indexes: {}", e.getMessage());
        }
    }
}
