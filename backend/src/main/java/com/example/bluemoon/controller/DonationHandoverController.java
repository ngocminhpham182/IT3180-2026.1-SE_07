package com.example.bluemoon.controller;

import com.example.bluemoon.dto.CancelHandoverRequest;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.ExportFormat;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.DonationHandoverService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** US-36: xem, hủy và xuất biên bản giao nhận tiền ủng hộ đã lập. */
@CrossOrigin
@RestController
@RequestMapping("/donation-handovers/{handoverId:[0-9]+}")
@RequiredArgsConstructor
public class DonationHandoverController {

    private final DonationHandoverService donationHandoverService;

    @GetMapping
    public ApiResponse<Map<String, Object>> get(@PathVariable Long handoverId) {
        return ApiResponse.success(
                "Lấy chi tiết biên bản giao nhận thành công",
                donationHandoverService.get(handoverId)
        );
    }

    @PatchMapping("/cancel")
    public ApiResponse<Map<String, Object>> cancel(
            @PathVariable Long handoverId,
            @Valid @RequestBody CancelHandoverRequest request,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ApiResponse.success(
                "Đã hủy biên bản giao nhận",
                donationHandoverService.cancel(handoverId, request.reason(), currentUser)
        );
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(
            @PathVariable Long handoverId,
            @RequestParam(required = false) ExportFormat format,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return donationHandoverService.export(handoverId, format, currentUser).toResponse();
    }
}
