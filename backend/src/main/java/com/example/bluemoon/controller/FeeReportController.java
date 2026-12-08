package com.example.bluemoon.controller;

import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.ExportFormat;
import com.example.bluemoon.model.enums.FeeReportType;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.FeeReportService;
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

/** US-35: lập báo cáo tình hình thu phí và xuất Excel/PDF (Kế toán, Ban quản trị). */
@CrossOrigin
@RestController
@RequestMapping("/reports/fee-collection")
@RequiredArgsConstructor
public class FeeReportController {

    private final FeeReportService feeReportService;

    @GetMapping
    public ApiResponse<Map<String, Object>> generate(
            @RequestParam(required = false) FeeReportType reportType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOfDate,
            @RequestParam(required = false) Long feeCategoryId,
            @RequestParam(required = false) String paymentStatus,
            @RequestParam(required = false) String paymentMethod,
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        FeeReportService.Query query = new FeeReportService.Query(
                reportType, fromDate, toDate, asOfDate, feeCategoryId, paymentStatus, paymentMethod, floor);
        Map<String, Object> data = feeReportService.generate(query, page, size, currentUser);
        String message = Boolean.TRUE.equals(data.remove("empty"))
                ? "Không có dữ liệu thu phí trong khoảng thời gian đã chọn"
                : "Lập báo cáo thu phí thành công";
        return ApiResponse.success(message, data);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(
            @RequestParam(required = false) FeeReportType reportType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOfDate,
            @RequestParam(required = false) Long feeCategoryId,
            @RequestParam(required = false) String paymentStatus,
            @RequestParam(required = false) String paymentMethod,
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) ExportFormat format,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        FeeReportService.Query query = new FeeReportService.Query(
                reportType, fromDate, toDate, asOfDate, feeCategoryId, paymentStatus, paymentMethod, floor);
        return feeReportService.export(query, format, currentUser).toResponse();
    }
}
