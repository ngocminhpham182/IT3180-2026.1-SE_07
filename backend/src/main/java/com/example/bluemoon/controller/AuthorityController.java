package com.example.bluemoon.controller;

import com.example.bluemoon.dto.AuthorityHouseholdResponse;
import com.example.bluemoon.dto.AuthorityResidentResponse;
import com.example.bluemoon.dto.AuthorityVerifyResponse;
import com.example.bluemoon.model.enums.AuthoritySearchType;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.AuthorityService;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@Validated
@RestController
@RequestMapping("/authority")
@RequiredArgsConstructor
public class AuthorityController {

    private final AuthorityService authorityService;

    @GetMapping("/residence/verify")
    public ResponseEntity<ApiResponse<AuthorityVerifyResponse>> verify(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) AuthoritySearchType searchType
    ) {
        AuthorityVerifyResponse response = authorityService.verify(keyword, searchType);
        return ResponseEntity.ok(
                ApiResponse.success("Tra cứu thông tin cư trú thành công", response)
        );
    }

    @GetMapping("/households/{id}")
    public ResponseEntity<ApiResponse<AuthorityHouseholdResponse>> getHousehold(
            @PathVariable @Positive Long id
    ) {
        AuthorityHouseholdResponse response = authorityService.getHousehold(id);
        return ResponseEntity.ok(
                ApiResponse.success("Lấy chi tiết xác thực hộ gia đình thành công", response)
        );
    }

    @GetMapping("/residents/{id}")
    public ResponseEntity<ApiResponse<AuthorityResidentResponse>> getResident(
            @PathVariable @Positive Long id
    ) {
        AuthorityResidentResponse response = authorityService.getResident(id);
        return ResponseEntity.ok(
                ApiResponse.success("Lấy hồ sơ nhân khẩu thành công", response)
        );
    }
}
