package com.example.bluemoon.controller;

import com.example.bluemoon.dto.*;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@Validated
@RestController
@RequestMapping("/me")
@RequiredArgsConstructor
public class MeController {

    private final UserService userService;
    private final MeService meService;
    private final ResidentRequestService residentRequestService;
    private final MeFinanceService meFinanceService;
    private final DonationCampaignService donationCampaignService;

    @GetMapping
    public ResponseEntity<ApiResponse<UserResponse>> getMe() {

        UserResponse response = userService.getMe();

        return ResponseEntity.ok(
                ApiResponse.success("OK", response)
        );
    }

    @GetMapping("/household")
    public ResponseEntity<ApiResponse<MyHouseholdResponse>> getMyHousehold(
            @AuthenticationPrincipal AppUser currentUser
    ) {
        MyHouseholdResponse response = residentRequestService.getMyHousehold(currentUser);
        return ResponseEntity.ok(
                ApiResponse.success("OK", response)
        );
    }

    @PutMapping
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request
    ) {

        UserResponse response =
                meService.updateProfile(request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Cập nhật hồ sơ thành công",
                        response
                )
        );
    }

    @PatchMapping("/password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request
    ) {

        meService.changePassword(request);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/receivables")
    public ResponseEntity<ApiResponse<PageResponse<MyReceivableItemResponse>>> getMyReceivables(
            @AuthenticationPrincipal AppUser currentUser,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long billingPeriodId,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        PageResponse<MyReceivableItemResponse> response = meFinanceService.getMyReceivables(
                currentUser, status, billingPeriodId, page, size
        );
        return ResponseEntity.ok(
                ApiResponse.success("Lấy danh sách khoản thu của hộ thành công", response)
        );
    }

    @GetMapping("/receivables/summary")
    public ResponseEntity<ApiResponse<MyReceivableSummaryResponse>> getMyReceivablesSummary(
            @AuthenticationPrincipal AppUser currentUser
    ) {
        MyReceivableSummaryResponse response = meFinanceService.getMyReceivablesSummary(currentUser);
        return ResponseEntity.ok(
                ApiResponse.success("Lấy thông tin tóm tắt công nợ thành công", response)
        );
    }

    @GetMapping("/payments")
    public ResponseEntity<ApiResponse<PageResponse<MyPaymentItemResponse>>> getMyPayments(
            @AuthenticationPrincipal AppUser currentUser,
            @RequestParam(required = false) Integer year,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        PageResponse<MyPaymentItemResponse> response = meFinanceService.getMyPayments(
                currentUser, year, page, size
        );
        return ResponseEntity.ok(
                ApiResponse.success("Lấy lịch sử thanh toán thành công", response)
        );
    }

    @GetMapping("/payments/{id}")
    public ResponseEntity<ApiResponse<PaymentReceiptDetailResponse>> getMyPaymentById(
            @AuthenticationPrincipal AppUser currentUser,
            @PathVariable @Positive Long id
    ) {
        PaymentReceiptDetailResponse response = meFinanceService.getMyPaymentById(currentUser, id);
        return ResponseEntity.ok(
                ApiResponse.success("Lấy chi tiết phiếu thu thành công", response)
        );
    }

    @GetMapping("/donations")
    public ResponseEntity<ApiResponse<PageResponse<MyDonationItemResponse>>> getMyDonations(
            @AuthenticationPrincipal AppUser currentUser,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        PageResponse<MyDonationItemResponse> response = donationCampaignService.getMyDonations(
                currentUser, page, size
        );
        return ResponseEntity.ok(
                ApiResponse.success("Lấy lịch sử đóng góp của hộ thành công", response)
        );
    }
}
