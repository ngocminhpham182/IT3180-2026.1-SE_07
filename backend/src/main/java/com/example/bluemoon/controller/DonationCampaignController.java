package com.example.bluemoon.controller;

import com.example.bluemoon.dto.*;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.DonationCampaignService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@Validated
@RestController
@RequestMapping("/donation-campaigns")
@RequiredArgsConstructor
public class DonationCampaignController {

    private final DonationCampaignService donationCampaignService;

    @PostMapping
    public ResponseEntity<ApiResponse<DonationCampaignResponse>> create(
            @Valid @RequestBody CreateDonationCampaignRequest request,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        DonationCampaignResponse response = donationCampaignService.create(request, currentUser);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo đợt vận động thành công", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<DonationCampaignResponse>>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        PageResponse<DonationCampaignResponse> response = donationCampaignService.list(
                status, keyword, page, size
        );
        return ResponseEntity.ok(
                ApiResponse.success("Lấy danh sách đợt vận động thành công", response)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DonationCampaignDetailResponse>> getById(
            @PathVariable @Positive Long id
    ) {
        DonationCampaignDetailResponse response = donationCampaignService.getById(id);
        return ResponseEntity.ok(
                ApiResponse.success("Lấy chi tiết đợt vận động thành công", response)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DonationCampaignResponse>> update(
            @PathVariable @Positive Long id,
            @Valid @RequestBody UpdateDonationCampaignRequest request
    ) {
        DonationCampaignResponse response = donationCampaignService.update(id, request);
        return ResponseEntity.ok(
                ApiResponse.success("Cập nhật đợt vận động thành công", response)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<DonationCampaignResponse>> updateStatus(
            @PathVariable @Positive Long id,
            @Valid @RequestBody UpdateDonationCampaignStatusRequest request
    ) {
        DonationCampaignResponse response = donationCampaignService.updateStatus(id, request);
        return ResponseEntity.ok(
                ApiResponse.success("Cập nhật trạng thái đợt vận động thành công", response)
        );
    }

    @PostMapping("/{id}/donations")
    public ResponseEntity<ApiResponse<DonationRecordResponse>> recordDonation(
            @PathVariable @Positive Long id,
            @Valid @RequestBody RecordDonationRequest request,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        DonationRecordResponse response = donationCampaignService.recordDonation(id, request, currentUser);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Ghi nhận đóng góp tự nguyện thành công", response));
    }

    @GetMapping("/{id}/donations")
    public ResponseEntity<ApiResponse<PageResponse<DonationListItemResponse>>> getDonations(
            @PathVariable @Positive Long id,
            @RequestParam(required = false) Long householdId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        PageResponse<DonationListItemResponse> response = donationCampaignService.getDonations(
                id, householdId, keyword, page, size
        );
        return ResponseEntity.ok(
                ApiResponse.success("Lấy danh sách các khoản đóng góp thành công", response)
        );
    }
}
