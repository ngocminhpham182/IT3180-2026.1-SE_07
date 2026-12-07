package com.example.bluemoon.controller;

import com.example.bluemoon.dto.PaymentInfoResponse;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.PaymentInfoService;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/** US-21: thông tin chuyển khoản và mã QR tĩnh cho cư dân. */
@CrossOrigin
@Validated
@RestController
@RequestMapping("/me")
@RequiredArgsConstructor
public class MePaymentController {

    private final PaymentInfoService paymentInfoService;

    @GetMapping("/payment-info")
    public ResponseEntity<ApiResponse<PaymentInfoResponse>> getPaymentInfo(
            @RequestParam(required = false) @Positive Long billingPeriodId,
            @RequestParam(required = false) Long householdId,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        PaymentInfoResponse response = paymentInfoService.getMyPaymentInfo(
                currentUser,
                billingPeriodId,
                householdId
        );

        return ResponseEntity.ok(
                ApiResponse.success(
                        response.allPaid()
                                ? "Căn hộ đã hoàn thành đóng phí kỳ này, không còn khoản nợ cần thanh toán"
                                : "Lấy thông tin chuyển khoản thành công",
                        response
                )
        );
    }
}
