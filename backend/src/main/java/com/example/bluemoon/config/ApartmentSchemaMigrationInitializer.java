package com.example.bluemoon.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Đồng bộ cấu trúc 2 bảng {@code apartment} và {@code household}:
 * <ul>
 *   <li>Chuyển dữ liệu căn hộ cũ trên bảng {@code household} (apartment_no, floor, area)
 *       sang bảng {@code apartment} và liên kết qua {@code household.apartment_id}.</li>
 *   <li>Xóa các cột cũ (apartment_no, floor, area, deleted_at) khỏi {@code household}
 *       và xóa {@code deleted_at} khỏi {@code apartment} nếu tồn tại.</li>
 * </ul>
 * Chạy an toàn, idempotent trên cả PostgreSQL và H2.
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class ApartmentSchemaMigrationInitializer implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        try {
            if (hasColumn("household", "apartment_no")) {
                log.info("Migrating legacy apartment columns from household to apartment table...");

                jdbcTemplate.execute("""
                        INSERT INTO apartment (apartment_no, floor, area, created_at, updated_at)
                        SELECT DISTINCT h.apartment_no, h.floor, h.area,
                               COALESCE(h.created_at, CURRENT_TIMESTAMP),
                               COALESCE(h.updated_at, CURRENT_TIMESTAMP)
                        FROM household h
                        WHERE h.apartment_no IS NOT NULL
                          AND NOT EXISTS (
                              SELECT 1
                              FROM apartment a
                              WHERE a.apartment_no = h.apartment_no
                          )
                        """);

                jdbcTemplate.execute("""
                        UPDATE household h
                        SET apartment_id = (
                            SELECT a.id
                            FROM apartment a
                            WHERE a.apartment_no = h.apartment_no
                            ORDER BY a.id ASC
                            LIMIT 1
                        )
                        WHERE h.apartment_id IS NULL
                          AND h.apartment_no IS NOT NULL
                        """);

                jdbcTemplate.execute("ALTER TABLE household DROP COLUMN IF EXISTS apartment_no");
                jdbcTemplate.execute("ALTER TABLE household DROP COLUMN IF EXISTS floor");
                jdbcTemplate.execute("ALTER TABLE household DROP COLUMN IF EXISTS area");
                log.info("Legacy apartment columns migrated to apartment table successfully.");
            }

            if (hasColumn("household", "deleted_at")) {
                jdbcTemplate.execute("ALTER TABLE household DROP COLUMN IF EXISTS deleted_at");
                log.info("Dropped deleted_at column from household table.");
            }

            if (hasColumn("apartment", "deleted_at")) {
                jdbcTemplate.execute("ALTER TABLE apartment DROP COLUMN IF EXISTS deleted_at");
                log.info("Dropped deleted_at column from apartment table.");
            }
        } catch (Exception e) {
            log.warn("Could not migrate apartment/household schema: {}", e.getMessage());
        }
    }

    private boolean hasColumn(String table, String column) {
        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.columns
                WHERE LOWER(table_name) = ?
                  AND LOWER(column_name) = ?
                """, Integer.class, table, column);
        return count != null && count > 0;
    }
}
