package com.example.bluemoon.controller;

import com.example.bluemoon.dto.BankPaymentConfigResponse;
import com.example.bluemoon.dto.UpdateBankPaymentConfigRequest;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.PaymentInfoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** US-21: cấu hình tài khoản nhận tiền và mã QR tĩnh của Ban quản trị. */
@CrossOrigin
@RestController
@RequestMapping("/payment-settings/bank-transfer")
@RequiredArgsConstructor
public class PaymentConfigController {

    private final PaymentInfoService paymentInfoService;

    @GetMapping
    public ResponseEntity<ApiResponse<BankPaymentConfigResponse>> get() {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Lấy cấu hình tài khoản ngân hàng thành công",
                        paymentInfoService.getBankTransferConfig()
                )
        );
    }

    @PutMapping
    public ResponseEntity<ApiResponse<BankPaymentConfigResponse>> update(
            @Valid @RequestBody UpdateBankPaymentConfigRequest request,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Cập nhật tài khoản ngân hàng thành công",
                        paymentInfoService.updateBankTransferConfig(request, currentUser)
                )
        );
    }
}
