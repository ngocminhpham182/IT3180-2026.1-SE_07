package com.example.bluemoon.service.export;

import com.example.bluemoon.model.enums.ExportFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;

/**
 * File nhị phân trả về từ các endpoint xuất báo cáo (API contract mục 1.4).
 *
 * @param exportId       id bản ghi {@code report_access_log} (header X-Export-Id), có thể null
 * @param documentStatus OFFICIAL/DRAFT cho biên bản giao nhận (header X-Document-Status), có thể null
 */
public record ExportFile(byte[] content, String filename, ExportFormat format, Long exportId, String documentStatus) {

    public static String contentType(ExportFormat format) {
        return switch (format) {
            case XLSX -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case PDF -> "application/pdf";
            case DOCX -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        };
    }

    /** Response 200 kèm Content-Type, Content-Disposition (tên ASCII + tên UTF-8) và các header truy vết. */
    public ResponseEntity<byte[]> toResponse() {
        String ascii = Normalizer.normalize(filename, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .replaceAll("[^A-Za-z0-9._-]", "_");
        String utf8 = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");

        ResponseEntity.BodyBuilder builder = ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType(format)))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + ascii + "\"; filename*=UTF-8''" + utf8)
                .header(HttpHeaders.CACHE_CONTROL, "no-store");
        if (exportId != null) {
            builder.header("X-Export-Id", String.valueOf(exportId));
        }
        if (documentStatus != null) {
            builder.header("X-Document-Status", documentStatus);
        }
        return builder.contentLength(content.length).body(content);
    }
}
