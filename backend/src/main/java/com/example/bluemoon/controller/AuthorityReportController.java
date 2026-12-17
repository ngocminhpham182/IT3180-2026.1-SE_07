package com.example.bluemoon.controller;

import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.ExportFormat;
import com.example.bluemoon.model.enums.ReportDetailLevel;
import com.example.bluemoon.model.enums.ResidenceGroupBy;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.AuthorityReportService;
import com.example.bluemoon.service.ResidencyDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Map;

/** US-37: báo cáo dân cư phục vụ quản lý cư trú, PCCC (cơ quan chức năng, Ban quản trị) – chỉ đọc. */
@CrossOrigin
@RestController
@RequestMapping("/authority/reports")
@RequiredArgsConstructor
public class AuthorityReportController {

    private final AuthorityReportService authorityReportService;
    private final ResidencyDashboardService residencyDashboardService;

    /** Số liệu tổng quan cư trú cho trang chủ (thẻ, biểu đồ, biến động gần đây), tính tại thời điểm gọi. */
    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard(@RequestParam(required = false) String granularity) {
        return ApiResponse.success("Lấy tổng quan cư trú thành công", residencyDashboardService.overview(granularity));
    }

    @GetMapping("/residence")
    public ApiResponse<Map<String, Object>> residence(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOfDate,
            @RequestParam(required = false) Long householdId,
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) ReportDetailLevel detailLevel,
            @RequestParam(required = false) String purpose,
            @RequestParam(required = false) String requestReference,
            @RequestParam(required = false) ResidenceGroupBy groupBy,
            @RequestParam(required = false) String residencyStatus,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        Map<String, Object> data = authorityReportService.residence(
                scope(asOfDate, householdId, floor, detailLevel, purpose, requestReference),
                groupBy, residencyStatus, page, size, currentUser);
        return ApiResponse.success(
                isEmpty(data) ? "Không có dữ liệu cư trú" : "Lấy báo cáo cư trú thành công", data);
    }

    @GetMapping("/residence/export")
    public ResponseEntity<byte[]> exportResidence(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOfDate,
            @RequestParam(required = false) Long householdId,
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) ReportDetailLevel detailLevel,
            @RequestParam(required = false) String purpose,
            @RequestParam(required = false) String requestReference,
            @RequestParam(required = false) ResidenceGroupBy groupBy,
            @RequestParam(required = false) String residencyStatus,
            @RequestParam(required = false) ExportFormat format,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return authorityReportService.exportResidence(
                scope(asOfDate, householdId, floor, detailLevel, purpose, requestReference),
                groupBy, residencyStatus, format, currentUser).toResponse();
    }

    @GetMapping("/movements")
    public ApiResponse<Map<String, Object>> movements(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) String movementType,
            @RequestParam(required = false) Long householdId,
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) ReportDetailLevel detailLevel,
            @RequestParam(required = false) String purpose,
            @RequestParam(required = false) String requestReference,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        Map<String, Object> data = authorityReportService.movements(
                scope(null, householdId, floor, detailLevel, purpose, requestReference),
                fromDate, toDate, movementType, page, size, currentUser);
        return ApiResponse.success(
                isEmpty(data)
                        ? "Không có biến động nhân khẩu trong khoảng thời gian đã chọn"
                        : "Lấy báo cáo biến động nhân khẩu thành công",
                data);
    }

    @GetMapping("/movements/export")
    public ResponseEntity<byte[]> exportMovements(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) String movementType,
            @RequestParam(required = false) Long householdId,
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) ReportDetailLevel detailLevel,
            @RequestParam(required = false) String purpose,
            @RequestParam(required = false) String requestReference,
            @RequestParam(required = false) ExportFormat format,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return authorityReportService.exportMovements(
                scope(null, householdId, floor, detailLevel, purpose, requestReference),
                fromDate, toDate, movementType, format, currentUser).toResponse();
    }

    @GetMapping("/fire-safety")
    public ApiResponse<Map<String, Object>> fireSafety(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOfDate,
            @RequestParam(required = false) Long householdId,
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) ReportDetailLevel detailLevel,
            @RequestParam(required = false) String purpose,
            @RequestParam(required = false) String requestReference,
            @RequestParam(required = false) Integer elderlyAgeFrom,
            @RequestParam(required = false) Integer childAgeUnder,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        Map<String, Object> data = authorityReportService.fireSafety(
                scope(asOfDate, householdId, floor, detailLevel, purpose, requestReference),
                elderlyAgeFrom, childAgeUnder, page, size, currentUser);
        return ApiResponse.success(
                isEmpty(data) ? "Không có dữ liệu cư trú" : "Lấy báo cáo phục vụ PCCC thành công", data);
    }

    @GetMapping("/fire-safety/export")
    public ResponseEntity<byte[]> exportFireSafety(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOfDate,
            @RequestParam(required = false) Long householdId,
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) ReportDetailLevel detailLevel,
            @RequestParam(required = false) String purpose,
            @RequestParam(required = false) String requestReference,
            @RequestParam(required = false) Integer elderlyAgeFrom,
            @RequestParam(required = false) Integer childAgeUnder,
            @RequestParam(required = false) ExportFormat format,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return authorityReportService.exportFireSafety(
                scope(asOfDate, householdId, floor, detailLevel, purpose, requestReference),
                elderlyAgeFrom, childAgeUnder, format, currentUser).toResponse();
    }

    private static AuthorityReportService.Scope scope(
            LocalDate asOfDate, Long householdId, Integer floor, ReportDetailLevel detailLevel,
            String purpose, String requestReference
    ) {
        return new AuthorityReportService.Scope(asOfDate, householdId, floor, detailLevel, purpose, requestReference);
    }

    private static boolean isEmpty(Map<String, Object> data) {
        return data.get("rows") instanceof PageResponse<?> page && page.totalElements() == 0;
    }
}
