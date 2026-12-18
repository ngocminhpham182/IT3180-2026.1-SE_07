package com.example.bluemoon.support;

import com.example.bluemoon.dto.PageResponse;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Lớp truy vấn SQL mỏng dùng cho các chức năng thống kê, báo cáo (US-29, 33, 34, 35, 36, 37).
 * <p>
 * Mỗi dòng kết quả được trả thành Map theo đúng bí danh cột (alias đặt trong dấu nháy kép,
 * ví dụ {@code AS "householdCode"}) để ánh xạ thẳng sang JSON của API contract.
 * Kiểu dữ liệu được chuẩn hóa: DATE → LocalDate, TIMESTAMPTZ → Instant,
 * số thập phân không có phần lẻ → số nguyên (tiền VND).
 */
@Component
public class Db {

    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    private static final RowMapper<Map<String, Object>> ROW_MAPPER = Db::mapRow;

    private final NamedParameterJdbcTemplate jdbc;
    private final boolean postgres;

    public Db(NamedParameterJdbcTemplate jdbc, DataSource dataSource) {
        this.jdbc = jdbc;
        this.postgres = detectPostgres(dataSource);
    }

    private static boolean detectPostgres(DataSource dataSource) {
        try (Connection connection = dataSource.getConnection()) {
            return connection.getMetaData().getDatabaseProductName().toLowerCase().contains("postgres");
        } catch (SQLException e) {
            return true;
        }
    }

    /** CSDL thật là PostgreSQL; bộ kiểm thử tích hợp chạy trên H2 (chế độ PostgreSQL). */
    public boolean isPostgres() {
        return postgres;
    }

    /** Biểu thức tham số cho cột JSONB (PostgreSQL cần ép kiểu tường minh từ chuỗi). */
    public String json(String paramName) {
        return postgres ? "CAST(:" + paramName + " AS jsonb)" : ":" + paramName;
    }

    public List<Map<String, Object>> list(String sql, Map<String, ?> params) {
        return jdbc.query(sql, source(params), ROW_MAPPER);
    }

    public Optional<Map<String, Object>> one(String sql, Map<String, ?> params) {
        List<Map<String, Object>> rows = list(sql, params);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    /** Dòng đầu tiên của câu truy vấn tổng hợp (luôn có đúng một dòng). */
    public Map<String, Object> single(String sql, Map<String, ?> params) {
        return one(sql, params).orElseGet(LinkedHashMap::new);
    }

    public long count(String sql, Map<String, ?> params) {
        Number value = jdbc.queryForObject(sql, source(params), Number.class);
        return value == null ? 0 : value.longValue();
    }

    public int update(String sql, Map<String, ?> params) {
        return jdbc.update(sql, source(params));
    }

    /** INSERT và trả về id tự sinh. */
    public long insert(String sql, Map<String, ?> params) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, source(params), keyHolder, new String[]{"id"});
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("Không lấy được id của bản ghi vừa tạo");
        }
        return key.longValue();
    }

    /**
     * Phân trang một câu SELECT: đếm tổng trên truy vấn gốc rồi lấy đúng trang yêu cầu.
     *
     * @param baseSql câu SELECT chưa có ORDER BY / LIMIT
     * @param orderBy mệnh đề sắp xếp (không gồm từ khóa ORDER BY)
     */
    public PageResponse<Map<String, Object>> page(
            String baseSql,
            String orderBy,
            Map<String, ?> params,
            Integer page,
            Integer size
    ) {
        int p = normalizePage(page);
        int s = normalizeSize(size);
        long total = count("SELECT COUNT(*) FROM (" + baseSql + ") page_source", params);

        Map<String, Object> pageParams = new LinkedHashMap<>(params);
        pageParams.put("pageLimit", s);
        pageParams.put("pageOffset", (long) (p - 1) * s);
        List<Map<String, Object>> content = total == 0
                ? List.of()
                : list(baseSql + " ORDER BY " + orderBy + " LIMIT :pageLimit OFFSET :pageOffset", pageParams);

        return new PageResponse<>(content, p, s, total, totalPages(total, s));
    }

    /** Phân trang một danh sách đã có sẵn trong bộ nhớ (báo cáo tổng hợp ít dòng). */
    public static <T> PageResponse<T> pageOf(List<T> all, Integer page, Integer size) {
        int p = normalizePage(page);
        int s = normalizeSize(size);
        int from = Math.min((p - 1) * s, all.size());
        int to = Math.min(from + s, all.size());
        return new PageResponse<>(List.copyOf(all.subList(from, to)), p, s, all.size(), totalPages(all.size(), s));
    }

    public static int normalizePage(Integer page) {
        return page == null || page < 1 ? 1 : page;
    }

    public static int normalizeSize(Integer size) {
        if (size == null || size < 1) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(size, MAX_PAGE_SIZE);
    }

    private static int totalPages(long total, int size) {
        return (int) ((total + size - 1) / size);
    }

    /** Mẫu LIKE không phân biệt hoa thường; cột so sánh cần bọc LOWER(...). */
    public static String like(String keyword) {
        String escaped = keyword.trim().toLowerCase()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }

    public static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    // ----- chuẩn hóa số liệu -----

    public static BigDecimal decimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        return new BigDecimal(value.toString());
    }

    public static long longValue(Object value) {
        return value == null ? 0L : ((Number) value).longValue();
    }

    /** Tiền VND: số nguyên, làm tròn HALF_UP. */
    public static BigDecimal vnd(Object value) {
        return decimal(value).setScale(0, RoundingMode.HALF_UP);
    }

    /** Tỷ lệ phần trăm 0–100, một chữ số thập phân; mẫu số bằng 0 → 0.0. */
    public static BigDecimal rate(Object part, Object total) {
        BigDecimal denominator = decimal(total);
        if (denominator.signum() == 0) {
            return BigDecimal.ZERO.setScale(1);
        }
        return decimal(part)
                .multiply(BigDecimal.valueOf(100))
                .divide(denominator, 1, RoundingMode.HALF_UP);
    }

    public static Timestamp timestamp(Instant instant) {
        return instant == null ? null : Timestamp.from(instant);
    }

    private static MapSqlParameterSource source(Map<String, ?> params) {
        MapSqlParameterSource source = new MapSqlParameterSource();
        if (params != null) {
            params.forEach((key, value) -> source.addValue(key, toSqlValue(value)));
        }
        return source;
    }

    private static Object toSqlValue(Object value) {
        if (value instanceof Instant instant) {
            return Timestamp.from(instant);
        }
        if (value instanceof Enum<?> e) {
            return e.name();
        }
        return value;
    }

    private static Map<String, Object> mapRow(ResultSet rs, int rowNum) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        Map<String, Object> row = new LinkedHashMap<>();
        for (int i = 1; i <= meta.getColumnCount(); i++) {
            row.put(meta.getColumnLabel(i), normalize(rs.getObject(i)));
        }
        return row;
    }

    private static Object normalize(Object value) {
        if (value instanceof BigDecimal decimal) {
            BigDecimal stripped = decimal.stripTrailingZeros();
            return stripped.scale() <= 0 ? stripped.setScale(0) : stripped;
        }
        if (value instanceof java.sql.Date date) {
            return date.toLocalDate();
        }
        if (value instanceof Timestamp ts) {
            return ts.toInstant();
        }
        if (value instanceof OffsetDateTime odt) {
            return odt.toInstant();
        }
        if (value instanceof java.sql.Clob clob) {
            // Cột TEXT trên một số CSDL (H2) trả về CLOB thay vì chuỗi.
            try {
                return clob.getSubString(1, (int) clob.length());
            } catch (SQLException e) {
                throw new IllegalStateException("Không đọc được dữ liệu văn bản", e);
            }
        }
        if (value instanceof Short s) {
            return s.intValue();
        }
        if (value instanceof LocalDate || value instanceof Instant) {
            return value;
        }
        if (value != null && value.getClass().getName().equals("org.postgresql.util.PGobject")) {
            return value.toString();
        }
        return value;
    }
}
