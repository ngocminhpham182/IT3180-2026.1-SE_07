package com.example.bluemoon.controller;

import com.example.bluemoon.dto.AuthorityHouseholdResponse;
import com.example.bluemoon.dto.AuthorityResidentResponse;
import com.example.bluemoon.dto.AuthorityVerifyResponse;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.AuthoritySearchType;
import com.example.bluemoon.model.enums.ReportDetailLevel;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.AuthorityService;
import com.example.bluemoon.service.ReportAccessLogService;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * US-07: Cơ quan chức năng tra cứu, xác thực thông tin cư trú (chỉ đọc), gồm tra theo số CCCD.
 * Mỗi lượt xem thành công ghi một dòng {@code report_access_log} (AC4): người xem, thời điểm,
 * từ khóa và dữ liệu đã xem.
 */
@CrossOrigin
@Validated
@RestController
@RequestMapping("/authority")
@RequiredArgsConstructor
public class AuthorityController {

    private final AuthorityService authorityService;
    private final ReportAccessLogService accessLogService;

    @GetMapping("/residence/verify")
    public ResponseEntity<ApiResponse<AuthorityVerifyResponse>> verify(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) AuthoritySearchType searchType,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        AuthorityVerifyResponse response = authorityService.verify(keyword, searchType);
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("keyword", keyword == null ? null : keyword.trim());
        params.put("searchType", searchType == null ? "AUTO" : searchType.name());
        logView("AUTHORITY_RESIDENCE_VERIFY", params, response.totalMatches(), currentUser);
        return ResponseEntity.ok(
                ApiResponse.success("Tra cứu thông tin cư trú thành công", response)
        );
    }

    @GetMapping("/households/{id}")
    public ResponseEntity<ApiResponse<AuthorityHouseholdResponse>> getHousehold(
            @PathVariable @Positive Long id,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        AuthorityHouseholdResponse response = authorityService.getHousehold(id);
        logView("AUTHORITY_HOUSEHOLD_DETAIL", Map.of("householdId", id), 1, currentUser);
        return ResponseEntity.ok(
                ApiResponse.success("Lấy chi tiết xác thực hộ gia đình thành công", response)
        );
    }

    @GetMapping("/residents/{id}")
    public ResponseEntity<ApiResponse<AuthorityResidentResponse>> getResident(
            @PathVariable @Positive Long id,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        AuthorityResidentResponse response = authorityService.getResident(id);
        logView("AUTHORITY_RESIDENT_DETAIL", Map.of("residentId", id), 1, currentUser);
        return ResponseEntity.ok(
                ApiResponse.success("Lấy hồ sơ nhân khẩu thành công", response)
        );
    }

    /** Ghi nhật ký trước khi trả dữ liệu: ghi lỗi thì yêu cầu thất bại, dữ liệu không được trả về. */
    private void logView(String reportCode, Map<String, Object> params, int rowCount, AppUser currentUser) {
        accessLogService.log(
                reportCode, "VIEW", null, ReportDetailLevel.PERSONAL, params, rowCount, null, null, currentUser
        );
    }
}
