package com.example.bluemoon.controller;

import com.example.bluemoon.dto.HouseholdDebtDetailResponse;
import com.example.bluemoon.dto.HouseholdDebtItemResponse;
import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.dto.PeriodDebtSummaryResponse;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.DebtTrackingService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@Validated
@RestController
@RequiredArgsConstructor
public class DebtTrackingController {

    private final DebtTrackingService debtTrackingService;

    @GetMapping("/billing-periods/{id}/household-debts")
    public ResponseEntity<ApiResponse<PageResponse<HouseholdDebtItemResponse>>> getHouseholdDebts(
            @PathVariable @Positive Long id,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        PageResponse<HouseholdDebtItemResponse> response = debtTrackingService.getHouseholdDebts(
                id, status, keyword, page, size
        );
        return ResponseEntity.ok(
                ApiResponse.success("Lấy danh sách công nợ hộ gia đình thành công", response)
        );
    }

    @GetMapping("/billing-periods/{id}/debt-summary")
    public ResponseEntity<ApiResponse<PeriodDebtSummaryResponse>> getDebtSummary(
            @PathVariable @Positive Long id
    ) {
        PeriodDebtSummaryResponse response = debtTrackingService.getDebtSummary(id);
        return ResponseEntity.ok(
                ApiResponse.success("Lấy tổng quan tình hình thu phí thành công", response)
        );
    }

    @GetMapping("/households/{id}/debt-details")
    public ResponseEntity<ApiResponse<HouseholdDebtDetailResponse>> getHouseholdDebtDetails(
            @PathVariable @Positive Long id,
            @RequestParam(required = false) Long billingPeriodId,
            @RequestParam(required = false) String status
    ) {
        HouseholdDebtDetailResponse response = debtTrackingService.getHouseholdDebtDetails(
                id, billingPeriodId, status
        );
        return ResponseEntity.ok(
                ApiResponse.success("Lấy chi tiết công nợ hộ gia đình thành công", response)
        );
    }
}
