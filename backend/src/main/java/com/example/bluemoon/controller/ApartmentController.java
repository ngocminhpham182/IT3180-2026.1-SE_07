package com.example.bluemoon.controller;

import com.example.bluemoon.dto.*;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.ApartmentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@Validated
@RestController
@RequestMapping("/apartments")
@RequiredArgsConstructor
public class ApartmentController {

    private final ApartmentService apartmentService;

    @PostMapping
    public ResponseEntity<ApiResponse<ApartmentResponse>> createApartment(
            @Valid @RequestBody CreateApartmentRequest request
    ) {
        ApartmentResponse response = apartmentService.createApartment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Tạo căn hộ thành công", response)
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ApartmentResponse>>> getApartments(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "false") boolean availableOnly,
            @RequestParam(required = false) Long excludeHouseholdId,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "20") @Min(1) int size
    ) {
        PageResponse<ApartmentResponse> response = apartmentService.getApartments(
                keyword,
                availableOnly,
                excludeHouseholdId,
                page,
                size
        );
        return ResponseEntity.ok(
                ApiResponse.success("Lấy danh sách căn hộ thành công", response)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ApartmentResponse>> getApartmentById(
            @PathVariable Long id
    ) {
        ApartmentResponse response = apartmentService.getApartmentById(id);
        return ResponseEntity.ok(
                ApiResponse.success("Lấy thông tin căn hộ thành công", response)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ApartmentResponse>> updateApartment(
            @PathVariable Long id,
            @Valid @RequestBody UpdateApartmentRequest request
    ) {
        ApartmentResponse response = apartmentService.updateApartment(id, request);
        return ResponseEntity.ok(
                ApiResponse.success("Cập nhật căn hộ thành công", response)
        );
    }
}
