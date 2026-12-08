package com.example.bluemoon.controller;

import com.example.bluemoon.dto.*;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.PaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@CrossOrigin
@Validated
@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/cash")
    public ResponseEntity<ApiResponse<CashPaymentResponse>> payCash(
            @Valid @RequestBody CashPaymentRequest request,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        CashPaymentResponse response = paymentService.payCash(request, currentUser);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Ghi nhận thu tiền mặt thành công", response));
    }

    @GetMapping("/receipts")
    public ResponseEntity<ApiResponse<PageResponse<PaymentReceiptListItemResponse>>> getReceipts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        PageResponse<PaymentReceiptListItemResponse> response = paymentService.getReceipts(
                keyword, fromDate, toDate, page, size
        );
        return ResponseEntity.ok(
                ApiResponse.success("Lấy danh sách phiếu thu thành công", response)
        );
    }

    @GetMapping("/receipts/{id}")
    public ResponseEntity<ApiResponse<PaymentReceiptDetailResponse>> getReceiptById(
            @PathVariable @Positive Long id
    ) {
        PaymentReceiptDetailResponse response = paymentService.getReceiptById(id);
        return ResponseEntity.ok(
                ApiResponse.success("Lấy chi tiết phiếu thu thành công", response)
        );
    }
}
