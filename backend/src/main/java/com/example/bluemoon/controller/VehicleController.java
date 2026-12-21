package com.example.bluemoon.controller;

import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.dto.VehicleReviewRequest;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.VehicleStatus;
import com.example.bluemoon.model.enums.VehicleType;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** US-28, US-30: Ban quản trị / Kế toán quản lý phương tiện đăng ký gửi của các hộ. */
@CrossOrigin
@RestController
@RequestMapping("/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @GetMapping
    public ApiResponse<PageResponse<Map<String, Object>>> list(
            @RequestParam(required = false) VehicleStatus status,
            @RequestParam(required = false) VehicleType vehicleType,
            @RequestParam(required = false) Long householdId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return ApiResponse.success(
                "Lấy danh sách phương tiện thành công",
                vehicleService.listAll(status, vehicleType, householdId, keyword, page, size)
        );
    }

    @PatchMapping("/{id:[0-9]+}/status")
    public ApiResponse<Map<String, Object>> review(
            @PathVariable Long id,
            @Valid @RequestBody VehicleReviewRequest request,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ApiResponse.success(
                "Đã cập nhật đăng ký gửi xe", vehicleService.review(id, request, currentUser));
    }
}
