package com.example.bluemoon.controller;

import com.example.bluemoon.dto.UtilityRateRequest;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.UtilityServiceType;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.UtilityRateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** US-29: cấu hình dịch vụ thu hộ. */
@CrossOrigin
@RestController
@RequestMapping("/utility-rates")
@RequiredArgsConstructor
public class UtilityRateController {

    private final UtilityRateService utilityRateService;

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list() {
        return ApiResponse.success(
                "Lấy cấu hình thu hộ thành công",
                utilityRateService.list().stream().map(UtilityRateService::toResponse).toList()
        );
    }

    @PutMapping("/{serviceType}")
    public ApiResponse<Map<String, Object>> upsert(
            @PathVariable UtilityServiceType serviceType,
            @Valid @RequestBody UtilityRateRequest request,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ApiResponse.success(
                "Đã lưu cấu hình thu hộ",
                UtilityRateService.toResponse(utilityRateService.upsert(serviceType, request, currentUser))
        );
    }
}
