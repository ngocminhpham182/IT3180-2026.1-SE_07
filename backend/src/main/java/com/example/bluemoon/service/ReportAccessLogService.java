package com.example.bluemoon.service;

import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.ExportFormat;
import com.example.bluemoon.model.enums.ReportDetailLevel;
import com.example.bluemoon.support.Db;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Nhật ký xuất báo cáo và truy cập dữ liệu cá nhân ({@code report_access_log}).
 * <p>
 * Được gọi bên trong transaction của service báo cáo: nếu ghi nhật ký thất bại thì exception
 * lan ra và dữ liệu không được trả về (US-37 AC4).
 */
@Service
@RequiredArgsConstructor
public class ReportAccessLogService {

    private final Db db;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    /**
     * @param action VIEW hoặc EXPORT
     * @param format định dạng file khi EXPORT, {@code null} khi VIEW
     * @return id bản ghi nhật ký (trả về client qua X-Export-Id / accessLogId)
     */
    public long log(
            String reportCode,
            String action,
            ExportFormat format,
            ReportDetailLevel detailLevel,
            Map<String, Object> params,
            int rowCount,
            String purpose,
            String requestReference,
            AppUser user
    ) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("reportCode", reportCode);
        values.put("action", action);
        values.put("format", format == null ? null : format.name());
        values.put("detailLevel", detailLevel == null ? null : detailLevel.name());
        values.put("params", objectMapper.writeValueAsString(params == null ? Map.of() : params));
        values.put("rowCount", rowCount);
        values.put("purpose", purpose);
        values.put("requestReference", requestReference);
        values.put("accessedBy", user.getId());
        values.put("accessedAt", Instant.now(clock));
        return db.insert("""
                INSERT INTO report_access_log (report_code, action, format, detail_level, params, row_count,
                                               purpose, request_reference, accessed_by, accessed_at)
                VALUES (:reportCode, :action, :format, :detailLevel, %s, :rowCount,
                        :purpose, :requestReference, :accessedBy, :accessedAt)
                """.formatted(db.json("params")), values);
    }
}
