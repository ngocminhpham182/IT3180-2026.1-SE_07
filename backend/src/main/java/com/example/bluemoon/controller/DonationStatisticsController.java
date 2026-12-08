package com.example.bluemoon.controller;

import com.example.bluemoon.dto.CreateDonationHandoverRequest;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.ExportFormat;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.DonationHandoverService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** US-36: thống kê một đợt vận động và các thao tác biên bản giao nhận gắn với đợt đó. */
@CrossOrigin
@RestController
@RequestMapping("/donation-campaigns/{id:[0-9]+}")
@RequiredArgsConstructor
public class DonationStatisticsController {

    private final DonationHandoverService donationHandoverService;

    @GetMapping("/statistics")
    public ApiResponse<Map<String, Object>> statistics(
            @PathVariable Long id,
            @RequestParam(required = false) Integer topLimit
    ) {
        return ApiResponse.success(
                "Lấy thống kê đợt vận động thành công",
                donationHandoverService.statistics(id, topLimit)
        );
    }

    @GetMapping("/statistics/export")
    public ResponseEntity<byte[]> exportStatistics(
            @PathVariable Long id,
            @RequestParam(required = false) ExportFormat format,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return donationHandoverService.exportStatistics(id, format, currentUser).toResponse();
    }

    @GetMapping("/handover-draft/export")
    public ResponseEntity<byte[]> exportDraft(
            @PathVariable Long id,
            @RequestParam(required = false) ExportFormat format,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return donationHandoverService.exportDraft(id, format, currentUser).toResponse();
    }

    @PostMapping("/handovers")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createHandover(
            @PathVariable Long id,
            @Valid @RequestBody CreateDonationHandoverRequest request,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                "Lập biên bản giao nhận thành công",
                donationHandoverService.create(id, request, currentUser)
        ));
    }

    @GetMapping("/handovers")
    public ApiResponse<List<Map<String, Object>>> handovers(
            @PathVariable Long id,
            @RequestParam(required = false) String status
    ) {
        return ApiResponse.success(
                "Lấy danh sách biên bản giao nhận thành công",
                donationHandoverService.list(id, status)
        );
    }
}
