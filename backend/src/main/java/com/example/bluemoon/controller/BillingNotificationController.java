package com.example.bluemoon.controller;

import com.example.bluemoon.dto.DebtReminderRequest;
import com.example.bluemoon.dto.FeeNoticeRequest;
import com.example.bluemoon.dto.NotificationBatchResponse;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** US-24, US-25: thông báo thu phí hàng tháng và nhắc nợ theo kỳ thu. */
@CrossOrigin
@RestController
@RequestMapping("/billing-periods/{id}/notifications")
@RequiredArgsConstructor
public class BillingNotificationController {

    private final NotificationService notificationService;

    @PostMapping("/fee-notices")
    public ResponseEntity<ApiResponse<NotificationBatchResponse>> sendFeeNotices(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) FeeNoticeRequest request,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        NotificationBatchResponse response =
                notificationService.sendFeeNotices(id, request, currentUser);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Đã phát thông báo thu phí kỳ " + response.billingPeriodCode(),
                        response
                ));
    }

    @PostMapping("/debt-reminders")
    public ResponseEntity<ApiResponse<NotificationBatchResponse>> sendDebtReminders(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) DebtReminderRequest request,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        NotificationBatchResponse response =
                notificationService.sendDebtReminders(id, request, currentUser);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đã gửi thông báo nhắc nợ", response));
    }
}
