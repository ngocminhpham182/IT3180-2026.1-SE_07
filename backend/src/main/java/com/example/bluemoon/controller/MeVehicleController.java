package com.example.bluemoon.controller;

import com.example.bluemoon.dto.CreateVehicleRequest;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** US-30: cư dân xem phương tiện, chỗ để xe, mức phí của hộ mình và đăng ký gửi xe. */
@CrossOrigin
@RestController
@RequestMapping("/me/vehicles")
@RequiredArgsConstructor
public class MeVehicleController {

    private final VehicleService vehicleService;

    @GetMapping
    public ApiResponse<Map<String, Object>> list(@AuthenticationPrincipal AppUser currentUser) {
        return ApiResponse.success(
                "Lấy thông tin gửi xe của hộ thành công", vehicleService.getMine(currentUser));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> register(
            @Valid @RequestBody CreateVehicleRequest request,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Đã gửi đăng ký gửi xe, chờ Ban quản trị xác nhận",
                        vehicleService.register(request, currentUser))
        );
    }

    @PostMapping("/{id:[0-9]+}/cancel")
    public ApiResponse<Map<String, Object>> cancel(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ApiResponse.success("Đã hủy đăng ký gửi xe", vehicleService.cancelMine(id, currentUser));
    }
}
