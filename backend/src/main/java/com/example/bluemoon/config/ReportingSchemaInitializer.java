package com.example.bluemoon.config;

import com.example.bluemoon.support.Db;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Tạo schema cho US-28, 29, 30, 31, 32, 33, 34, 35, 36, 37 (API contract mục 3) lúc khởi động, theo kiểu
 * {@code IF NOT EXISTS} nên chạy lại nhiều lần vẫn an toàn và không sửa bảng đã có.
 * <p>
 * Ngoài các bảng mới của 6 User Story này, lớp còn bảo đảm sự tồn tại của các cấu trúc
 * Sprint 2 mà báo cáo phụ thuộc (API_CONTRACT_SPRINT2 mục 3): hai cột thanh toán của
 * {@code receivable}, bảng phiếu thu và bảng đợt vận động/đóng góp. Nếu US-15/US-18 đã tạo
 * các bảng đó thì các lệnh dưới đây không làm gì.
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class ReportingSchemaInitializer implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;
    private final Db db;

    /** Cấu trúc Sprint 2 (US-15, US-16, US-18) mà thống kê và báo cáo đọc dữ liệu. */
    private static final List<String> DEPENDENCIES = List.of(
            "ALTER TABLE receivable ADD COLUMN IF NOT EXISTS paid_amount NUMERIC(14, 2) NOT NULL DEFAULT 0",
            "ALTER TABLE receivable ADD COLUMN IF NOT EXISTS payment_status VARCHAR(20) NOT NULL DEFAULT 'UNPAID'",
            """
            CREATE TABLE IF NOT EXISTS payment_receipt (
                id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                receipt_code   VARCHAR(30)    NOT NULL UNIQUE,
                household_id   BIGINT         NOT NULL REFERENCES household (id) ON DELETE RESTRICT,
                total_amount   NUMERIC(14, 2) NOT NULL CHECK (total_amount > 0),
                payment_method VARCHAR(20)    NOT NULL DEFAULT 'CASH' CHECK (payment_method IN ('CASH', 'TRANSFER')),
                payment_date   DATE           NOT NULL,
                note           VARCHAR(500),
                created_by     BIGINT         NOT NULL REFERENCES app_user (id) ON DELETE RESTRICT,
                created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """,
            "CREATE INDEX IF NOT EXISTS idx_receipt_household ON payment_receipt (household_id)",
            "CREATE INDEX IF NOT EXISTS idx_receipt_date ON payment_receipt (payment_date DESC)",
            """
            CREATE TABLE IF NOT EXISTS payment_receipt_detail (
                id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                receipt_id     BIGINT         NOT NULL REFERENCES payment_receipt (id) ON DELETE CASCADE,
                receivable_id  BIGINT         NOT NULL REFERENCES receivable (id) ON DELETE RESTRICT,
                amount_paid    NUMERIC(14, 2) NOT NULL CHECK (amount_paid > 0),
                created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """,
            "CREATE INDEX IF NOT EXISTS idx_receipt_detail_receivable ON payment_receipt_detail (receivable_id)",
            """
            CREATE TABLE IF NOT EXISTS donation_campaign (
                id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                code           VARCHAR(30)    NOT NULL UNIQUE,
                title          VARCHAR(200)   NOT NULL,
                description    TEXT,
                target_amount  NUMERIC(14, 2) DEFAULT 0 CHECK (target_amount >= 0),
                start_date     DATE           NOT NULL,
                end_date       DATE           NOT NULL,
                status         VARCHAR(20)    NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN', 'CLOSED')),
                created_by     BIGINT         NOT NULL REFERENCES app_user (id) ON DELETE RESTRICT,
                created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                updated_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                CHECK (end_date >= start_date)
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS donation_record (
                id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                campaign_id    BIGINT         NOT NULL REFERENCES donation_campaign (id) ON DELETE RESTRICT,
                household_id   BIGINT         REFERENCES household (id) ON DELETE RESTRICT,
                resident_id    BIGINT         REFERENCES resident (id) ON DELETE RESTRICT,
                donor_name     VARCHAR(150)   NOT NULL,
                amount         NUMERIC(14, 2) NOT NULL CHECK (amount > 0),
                donation_date  DATE           NOT NULL,
                note           VARCHAR(500),
                recorded_by    BIGINT         NOT NULL REFERENCES app_user (id) ON DELETE RESTRICT,
                recorded_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """,
            "CREATE INDEX IF NOT EXISTS idx_donation_campaign ON donation_record (campaign_id)",
            "CREATE INDEX IF NOT EXISTS idx_donation_household ON donation_record (household_id)"
    );

    /** Bảng và index mới của contract US-29, 33, 34, 35, 36, 37. */
    private static final List<String> TABLES = List.of(
            // ----- US-29: cấu hình thu hộ và khoản thu hộ -----
            """
            CREATE TABLE IF NOT EXISTS utility_rate (
                id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                service_type      VARCHAR(30)    NOT NULL UNIQUE
                                  CHECK (service_type IN ('ELECTRICITY','WATER','INTERNET','PARKING_CAR','PARKING_MOTORBIKE','PARKING_BICYCLE')),
                fee_category_id   BIGINT         NOT NULL REFERENCES fee_category (id) ON DELETE RESTRICT,
                provider_name     VARCHAR(150),
                input_mode        VARCHAR(20)    NOT NULL CHECK (input_mode IN ('FIXED_AMOUNT','METER_READING','QUANTITY')),
                pricing_model     VARCHAR(10)    CHECK (pricing_model IN ('FLAT','TIERED')),
                unit_price        NUMERIC(12, 2) CHECK (unit_price >= 0),
                unit_label        VARCHAR(20),
                vat_rate          NUMERIC(5, 2)  NOT NULL DEFAULT 0 CHECK (vat_rate BETWEEN 0 AND 100),
                is_active         BOOLEAN        NOT NULL DEFAULT TRUE,
                updated_by        BIGINT         REFERENCES app_user (id) ON DELETE RESTRICT,
                updated_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS utility_rate_tier (
                id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                utility_rate_id BIGINT         NOT NULL REFERENCES utility_rate (id) ON DELETE CASCADE,
                tier_no         SMALLINT       NOT NULL CHECK (tier_no >= 1),
                from_unit       NUMERIC(12, 2) NOT NULL CHECK (from_unit >= 0),
                to_unit         NUMERIC(12, 2),
                unit_price      NUMERIC(12, 2) NOT NULL CHECK (unit_price >= 0),
                CONSTRAINT uq_rate_tier UNIQUE (utility_rate_id, tier_no)
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS utility_charge (
                id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                billing_period_id  BIGINT         NOT NULL REFERENCES billing_period (id) ON DELETE RESTRICT,
                household_id       BIGINT         NOT NULL REFERENCES household (id) ON DELETE RESTRICT,
                service_type       VARCHAR(30)    NOT NULL,
                input_mode         VARCHAR(20)    NOT NULL,
                previous_index     NUMERIC(12, 2),
                current_index      NUMERIC(12, 2),
                quantity           NUMERIC(12, 2) CHECK (quantity >= 0),
                subtotal           NUMERIC(14, 2) NOT NULL CHECK (subtotal >= 0),
                vat_amount         NUMERIC(14, 2) NOT NULL DEFAULT 0 CHECK (vat_amount >= 0),
                amount             NUMERIC(14, 2) NOT NULL CHECK (amount >= 0),
                provider_reference VARCHAR(100),
                pricing_snapshot   JSONB          NOT NULL DEFAULT '{}',
                receivable_id      BIGINT         UNIQUE REFERENCES receivable (id) ON DELETE RESTRICT,
                note               VARCHAR(500),
                version            BIGINT         NOT NULL DEFAULT 0,
                created_by         BIGINT         NOT NULL REFERENCES app_user (id) ON DELETE RESTRICT,
                updated_by         BIGINT         REFERENCES app_user (id) ON DELETE RESTRICT,
                created_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                updated_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT uq_utility_charge UNIQUE (billing_period_id, household_id, service_type),
                CHECK (current_index IS NULL OR previous_index IS NULL OR current_index >= previous_index)
            )
            """,
            "CREATE INDEX IF NOT EXISTS idx_utility_charge_period ON utility_charge (billing_period_id, service_type)",
            "CREATE INDEX IF NOT EXISTS idx_utility_charge_household ON utility_charge (household_id, service_type)",

            // ----- US-33: góp ý và đánh giá dịch vụ -----
            """
            CREATE TABLE IF NOT EXISTS feedback (
                id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                code                  VARCHAR(30)   NOT NULL UNIQUE,
                created_by            BIGINT        NOT NULL REFERENCES app_user (id) ON DELETE RESTRICT,
                sender_role           VARCHAR(20)   NOT NULL CHECK (sender_role IN ('RESIDENT','BQT','ACCOUNTANT')),
                household_id          BIGINT        REFERENCES household (id) ON DELETE RESTRICT,
                resident_id           BIGINT        REFERENCES resident (id) ON DELETE RESTRICT,
                feedback_type         VARCHAR(20)   NOT NULL CHECK (feedback_type IN ('SUGGESTION','COMPLAINT','SERVICE_RATING')),
                category              VARCHAR(30)   NOT NULL
                                      CHECK (category IN ('SECURITY','CLEANING','ELEVATOR','PARKING','ELECTRICITY_WATER','TECHNICAL','RECEPTION','FEE_BILLING','OTHER')),
                rating                SMALLINT      CHECK (rating BETWEEN 1 AND 5),
                title                 VARCHAR(200),
                content               TEXT          NOT NULL CHECK (TRIM(content) <> ''),
                attachment_urls       JSONB         NOT NULL DEFAULT '[]',
                status                VARCHAR(20)   NOT NULL DEFAULT 'NEW'
                                      CHECK (status IN ('NEW','IN_PROGRESS','RESOLVED','REJECTED')),
                resolved_at           TIMESTAMP WITH TIME ZONE,
                sender_last_read_at   TIMESTAMP WITH TIME ZONE,
                created_at            TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                updated_at            TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                CHECK (feedback_type <> 'SERVICE_RATING' OR rating IS NOT NULL),
                CHECK (sender_role <> 'RESIDENT' OR household_id IS NOT NULL)
            )
            """,
            "CREATE INDEX IF NOT EXISTS idx_feedback_creator ON feedback (created_by, created_at DESC)",
            "CREATE INDEX IF NOT EXISTS idx_feedback_household ON feedback (household_id, created_at DESC)",
            "CREATE INDEX IF NOT EXISTS idx_feedback_status ON feedback (status, created_at DESC)",
            """
            CREATE TABLE IF NOT EXISTS feedback_response (
                id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                feedback_id   BIGINT       NOT NULL REFERENCES feedback (id) ON DELETE RESTRICT,
                responder_id  BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE RESTRICT,
                content       TEXT         NOT NULL,
                is_internal   BOOLEAN      NOT NULL DEFAULT FALSE,
                created_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """,
            "CREATE INDEX IF NOT EXISTS idx_feedback_response ON feedback_response (feedback_id, created_at)",

            // ----- US-31, US-32: yêu cầu sửa chữa / sự cố kỹ thuật -----
            """
            CREATE TABLE IF NOT EXISTS repair_request (
                id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                code             VARCHAR(40)   NOT NULL UNIQUE,
                created_by       BIGINT        NOT NULL REFERENCES app_user (id) ON DELETE RESTRICT,
                household_id     BIGINT        NOT NULL REFERENCES household (id) ON DELETE RESTRICT,
                resident_id      BIGINT        REFERENCES resident (id) ON DELETE RESTRICT,
                category         VARCHAR(20)   NOT NULL
                                 CHECK (category IN ('ELECTRICITY','WATER','ELEVATOR','STRUCTURE','EQUIPMENT','OTHER')),
                title            VARCHAR(200)  NOT NULL,
                description      TEXT          NOT NULL CHECK (TRIM(description) <> ''),
                location         VARCHAR(200)  NOT NULL,
                occurred_at      TIMESTAMP WITH TIME ZONE,
                attachment_urls  JSONB         NOT NULL DEFAULT '[]',
                status           VARCHAR(20)   NOT NULL DEFAULT 'NEW'
                                 CHECK (status IN ('NEW','IN_PROGRESS','DONE','REJECTED')),
                resolved_at      TIMESTAMP WITH TIME ZONE,
                created_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                updated_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """,
            "CREATE INDEX IF NOT EXISTS idx_repair_creator ON repair_request (created_by, created_at DESC)",
            "CREATE INDEX IF NOT EXISTS idx_repair_status ON repair_request (status, created_at DESC)",
            """
            CREATE TABLE IF NOT EXISTS repair_request_history (
                id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                repair_request_id  BIGINT       NOT NULL REFERENCES repair_request (id) ON DELETE CASCADE,
                from_status        VARCHAR(20),
                to_status          VARCHAR(20)  NOT NULL,
                note               VARCHAR(1000),
                changed_by         BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE RESTRICT,
                changed_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """,
            "CREATE INDEX IF NOT EXISTS idx_repair_history ON repair_request_history (repair_request_id, changed_at)",
            "CREATE INDEX IF NOT EXISTS idx_repair_household ON repair_request (household_id, created_at DESC)",
            // Ảnh đính kèm yêu cầu sửa chữa, lưu trong CSDL; repair_request_id trống cho tới khi gửi yêu cầu.
            """
            CREATE TABLE IF NOT EXISTS repair_attachment (
                id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                repair_request_id  BIGINT       REFERENCES repair_request (id) ON DELETE CASCADE,
                household_id       BIGINT       NOT NULL REFERENCES household (id) ON DELETE RESTRICT,
                uploaded_by        BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE RESTRICT,
                file_name          VARCHAR(200) NOT NULL,
                content_type       VARCHAR(50)  NOT NULL CHECK (content_type IN ('image/jpeg','image/png','image/webp')),
                size_bytes         BIGINT       NOT NULL CHECK (size_bytes > 0),
                content            BYTEA        NOT NULL,
                created_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """,
            "CREATE INDEX IF NOT EXISTS idx_repair_attachment_request ON repair_attachment (repair_request_id)",
            "CREATE INDEX IF NOT EXISTS idx_repair_attachment_uploader ON repair_attachment (uploaded_by, repair_request_id)",

            // ----- US-28, US-30: phương tiện đăng ký gửi -----
            """
            CREATE TABLE IF NOT EXISTS vehicle (
                id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                household_id   BIGINT       NOT NULL REFERENCES household (id) ON DELETE RESTRICT,
                vehicle_type   VARCHAR(20)  NOT NULL CHECK (vehicle_type IN ('MOTORBIKE','CAR','BICYCLE')),
                license_plate  VARCHAR(20),
                brand          VARCHAR(100),
                color          VARCHAR(50),
                note           VARCHAR(500),
                parking_slot   VARCHAR(30),
                status         VARCHAR(20)  NOT NULL DEFAULT 'PENDING'
                               CHECK (status IN ('PENDING','ACTIVE','REJECTED','CANCELLED')),
                review_note    VARCHAR(500),
                requested_by   BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE RESTRICT,
                reviewed_by    BIGINT       REFERENCES app_user (id) ON DELETE RESTRICT,
                reviewed_at    TIMESTAMP WITH TIME ZONE,
                created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                updated_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                CHECK (vehicle_type = 'BICYCLE' OR license_plate IS NOT NULL)
            )
            """,
            "CREATE INDEX IF NOT EXISTS idx_vehicle_household ON vehicle (household_id, status)",
            "CREATE INDEX IF NOT EXISTS idx_vehicle_plate ON vehicle (license_plate)",

            // ----- US-34, US-35: index phục vụ tổng hợp -----
            "CREATE INDEX IF NOT EXISTS idx_billing_period_start ON billing_period (start_date)",
            "CREATE INDEX IF NOT EXISTS idx_receivable_period_status ON receivable (billing_period_id, payment_status)",

            // ----- US-36: biên bản giao nhận tiền ủng hộ -----
            """
            CREATE TABLE IF NOT EXISTS donation_handover (
                id                        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                code                      VARCHAR(30)    NOT NULL UNIQUE,
                campaign_id               BIGINT         NOT NULL REFERENCES donation_campaign (id) ON DELETE RESTRICT,
                handover_date             DATE           NOT NULL,
                amount                    NUMERIC(14, 2) NOT NULL CHECK (amount > 0),
                location                  VARCHAR(255)   NOT NULL,
                deliverer_representative  VARCHAR(150)   NOT NULL,
                deliverer_position        VARCHAR(100)   NOT NULL,
                receiver_organization     VARCHAR(255)   NOT NULL,
                receiver_representative   VARCHAR(150)   NOT NULL,
                receiver_position         VARCHAR(100)   NOT NULL,
                receiver_phone            VARCHAR(20),
                witnesses                 JSONB          NOT NULL DEFAULT '[]',
                stats_snapshot            JSONB          NOT NULL,
                note                      VARCHAR(500),
                status                    VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','CANCELLED')),
                cancel_reason             VARCHAR(500),
                cancelled_by              BIGINT         REFERENCES app_user (id) ON DELETE RESTRICT,
                cancelled_at              TIMESTAMP WITH TIME ZONE,
                created_by                BIGINT         NOT NULL REFERENCES app_user (id) ON DELETE RESTRICT,
                created_at                TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """,
            "CREATE INDEX IF NOT EXISTS idx_handover_campaign ON donation_handover (campaign_id)",

            // ----- US-35, 36, 37: nhật ký xuất báo cáo và truy cập dữ liệu cá nhân -----
            """
            CREATE TABLE IF NOT EXISTS report_access_log (
                id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                report_code        VARCHAR(50)  NOT NULL,
                action             VARCHAR(10)  NOT NULL CHECK (action IN ('VIEW','EXPORT')),
                format             VARCHAR(10)  CHECK (format IN ('XLSX','PDF','DOCX')),
                detail_level       VARCHAR(10)  CHECK (detail_level IN ('SUMMARY','PERSONAL')),
                params             JSONB        NOT NULL DEFAULT '{}',
                row_count          INTEGER      NOT NULL DEFAULT 0,
                purpose            VARCHAR(255),
                request_reference  VARCHAR(100),
                accessed_by        BIGINT       NOT NULL REFERENCES app_user (id) ON DELETE RESTRICT,
                accessed_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """,
            "CREATE INDEX IF NOT EXISTS idx_access_log_user ON report_access_log (accessed_by, accessed_at DESC)"
    );

    /** Phần chỉ PostgreSQL hỗ trợ: partial index và trigger chống sửa góp ý (US-33 AC5). */
    private static final List<String> POSTGRES_ONLY = List.of(
            "CREATE INDEX IF NOT EXISTS idx_receivable_due_date ON receivable (due_date) WHERE payment_status <> 'PAID'",
            "CREATE INDEX IF NOT EXISTS idx_access_log_personal ON report_access_log (accessed_at DESC) WHERE detail_level = 'PERSONAL'",
            // Một biển số chỉ có tối đa một đăng ký đang chờ duyệt hoặc đang gửi (US-30 AC2).
            "CREATE UNIQUE INDEX IF NOT EXISTS uq_vehicle_plate_live ON vehicle (license_plate) WHERE status IN ('PENDING','ACTIVE')",
            // Một chỗ để xe chỉ xếp cho một xe đang gửi, không phân biệt hoa thường.
            "CREATE UNIQUE INDEX IF NOT EXISTS uq_vehicle_slot_active ON vehicle (LOWER(parking_slot)) WHERE status = 'ACTIVE' AND parking_slot IS NOT NULL",
            """
            CREATE OR REPLACE FUNCTION trg_feedback_immutable() RETURNS trigger AS $$
            BEGIN
                IF NEW.content IS DISTINCT FROM OLD.content
                   OR NEW.title IS DISTINCT FROM OLD.title
                   OR NEW.rating IS DISTINCT FROM OLD.rating
                   OR NEW.feedback_type IS DISTINCT FROM OLD.feedback_type
                   OR NEW.category IS DISTINCT FROM OLD.category
                   OR NEW.attachment_urls IS DISTINCT FROM OLD.attachment_urls
                   OR NEW.created_by IS DISTINCT FROM OLD.created_by
                   OR NEW.household_id IS DISTINCT FROM OLD.household_id
                   OR NEW.created_at IS DISTINCT FROM OLD.created_at THEN
                    RAISE EXCEPTION 'feedback content is immutable';
                END IF;
                RETURN NEW;
            END;
            $$ LANGUAGE plpgsql
            """,
            "DROP TRIGGER IF EXISTS feedback_immutable ON feedback",
            """
            CREATE TRIGGER feedback_immutable BEFORE UPDATE ON feedback
                FOR EACH ROW EXECUTE FUNCTION trg_feedback_immutable()
            """
    );

    @Override
    public void run(ApplicationArguments args) {
        int failures = execute(DEPENDENCIES) + execute(TABLES);
        if (db.isPostgres()) {
            failures += execute(POSTGRES_ONLY);
        }
        if (failures == 0) {
            log.info("Reporting schema (US-29, 33, 34, 35, 36, 37) is ready.");
        } else {
            log.error("Reporting schema is incomplete: {} statement(s) failed. See errors above.", failures);
        }
    }

    private int execute(List<String> statements) {
        int failures = 0;
        for (String statement : statements) {
            try {
                jdbcTemplate.execute(portable(statement));
            } catch (Exception e) {
                failures++;
                log.error("Could not apply schema statement [{}]: {}", firstLine(statement), e.getMessage());
            }
        }
        return failures;
    }

    /** H2 (kiểm thử) không có kiểu JSONB/TEXT như PostgreSQL nên thay bằng VARCHAR. */
    private String portable(String statement) {
        if (db.isPostgres()) {
            return statement;
        }
        return statement
                .replace(" BYTEA ", " VARBINARY(6000000) ")
                .replace(" JSONB ", " VARCHAR(8000) ")
                .replace(" TEXT ", " VARCHAR(8000) ")
                .replace(" TEXT,", " VARCHAR(8000),");
    }

    private static String firstLine(String statement) {
        String trimmed = statement.strip();
        int newline = trimmed.indexOf('\n');
        return newline < 0 ? trimmed : trimmed.substring(0, newline);
    }
}
