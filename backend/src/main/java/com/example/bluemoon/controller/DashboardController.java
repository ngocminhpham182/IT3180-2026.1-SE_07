package com.example.bluemoon.controller;

import com.example.bluemoon.model.enums.StatisticGranularity;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.FeeStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** US-34: bảng điều khiển tổng quan tình hình thu phí (Ban quản trị, Kế toán). */
@CrossOrigin
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final FeeStatisticsService feeStatisticsService;

    @GetMapping("/fee-overview")
    public ApiResponse<Map<String, Object>> overview(
            @RequestParam(required = false) Long billingPeriodId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month
    ) {
        Map<String, Object> data = feeStatisticsService.overview(billingPeriodId, year, month);
        String message = Boolean.TRUE.equals(data.get("hasData"))
                ? "Lấy tổng quan tình hình thu phí thành công"
                : "Chưa có dữ liệu thu trong phạm vi đã chọn";
        return ApiResponse.success(message, data);
    }

    @GetMapping("/fee-statistics")
    public ApiResponse<Map<String, Object>> statistics(
            @RequestParam(required = false) StatisticGranularity granularity,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer fromYear,
            @RequestParam(required = false) Integer toYear
    ) {
        Map<String, Object> data = feeStatisticsService.statistics(granularity, year, fromYear, toYear);
        String message = granularity == StatisticGranularity.MONTH
                ? "Lấy thống kê thu phí theo tháng thành công"
                : "Lấy thống kê thu phí theo năm thành công";
        return ApiResponse.success(message, data);
    }

    @GetMapping("/top-debtors")
    public ApiResponse<List<Map<String, Object>>> topDebtors(@RequestParam(required = false) Integer limit) {
        return ApiResponse.success(
                "Lấy danh sách hộ nợ nhiều nhất thành công",
                feeStatisticsService.topDebtors(limit)
        );
    }
}
