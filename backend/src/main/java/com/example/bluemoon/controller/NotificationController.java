package com.example.bluemoon.controller;

import com.example.bluemoon.dto.BroadcastNotificationRequest;
import com.example.bluemoon.dto.NotificationBatchResponse;
import com.example.bluemoon.dto.NotificationBatchSummaryResponse;
import com.example.bluemoon.dto.NotificationDeliveryItemResponse;
import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.NotificationBatchStatus;
import com.example.bluemoon.model.enums.NotificationDeliveryStatus;
import com.example.bluemoon.model.enums.NotificationType;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.NotificationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/** US-26 và lịch sử các đợt gửi thông báo (US-24, US-25, US-26). */
@CrossOrigin
@Validated
@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/broadcast")
    public ResponseEntity<ApiResponse<NotificationBatchResponse>> broadcast(
            @Valid @RequestBody BroadcastNotificationRequest request,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Đã gửi thông báo",
                        notificationService.broadcast(request, currentUser)
                ));
    }

    @GetMapping("/batches")
    public ResponseEntity<ApiResponse<PageResponse<NotificationBatchSummaryResponse>>> listBatches(
            @RequestParam(required = false) NotificationType type,

            @RequestParam(required = false) Long billingPeriodId,

            @RequestParam(required = false) NotificationBatchStatus status,

            @RequestParam(defaultValue = "1")
            @Min(value = 1, message = "page phải lớn hơn hoặc bằng 1")
            int page,

            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "size phải lớn hơn 0")
            @Max(value = 100, message = "size không được vượt quá 100")
            int size
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Lấy danh sách thành công",
                        notificationService.listBatches(type, billingPeriodId, status, page, size)
                )
        );
    }

    @GetMapping("/batches/{batchId}")
    public ResponseEntity<ApiResponse<NotificationBatchResponse>> getBatch(
            @PathVariable Long batchId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Lấy chi tiết đợt gửi thành công",
                        notificationService.getBatch(batchId)
                )
        );
    }

    @GetMapping("/batches/{batchId}/deliveries")
    public ResponseEntity<ApiResponse<PageResponse<NotificationDeliveryItemResponse>>> listDeliveries(
            @PathVariable Long batchId,

            @RequestParam(required = false) NotificationDeliveryStatus deliveryStatus,

            @RequestParam(required = false) String keyword,

            @RequestParam(defaultValue = "1")
            @Min(value = 1, message = "page phải lớn hơn hoặc bằng 1")
            int page,

            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "size phải lớn hơn 0")
            @Max(value = 100, message = "size không được vượt quá 100")
            int size
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Lấy danh sách thành công",
                        notificationService.listDeliveries(
                                batchId, deliveryStatus, keyword, page, size
                        )
                )
        );
    }

    @PostMapping("/batches/{batchId}/retry")
    public ResponseEntity<ApiResponse<NotificationBatchResponse>> retry(
            @PathVariable Long batchId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Đã gửi lại thông báo cho các hộ gửi lỗi",
                        notificationService.retry(batchId)
                )
        );
    }
}
