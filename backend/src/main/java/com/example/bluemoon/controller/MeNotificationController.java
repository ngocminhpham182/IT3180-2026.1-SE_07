package com.example.bluemoon.controller;

import com.example.bluemoon.dto.MarkAllReadResponse;
import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.dto.ResidentNotificationResponse;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.NotificationType;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.ResidentNotificationService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/** US-27: cư dân xem danh sách thông báo của hộ mình. */
@CrossOrigin
@Validated
@RestController
@RequestMapping("/me/notifications")
@RequiredArgsConstructor
public class MeNotificationController {

    private final ResidentNotificationService residentNotificationService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ResidentNotificationResponse>>> list(
            // AC4: mặc định chỉ hiển thị thông báo quan trọng.
            @RequestParam(defaultValue = "true") boolean importantOnly,

            @RequestParam(required = false) NotificationType type,

            @RequestParam(defaultValue = "false") boolean unreadOnly,

            @RequestParam(defaultValue = "1")
            @Min(value = 1, message = "page phải lớn hơn hoặc bằng 1")
            int page,

            @RequestParam(defaultValue = "20")
            @Min(value = 1, message = "size phải lớn hơn 0")
            @Max(value = 100, message = "size không được vượt quá 100")
            int size,

            @AuthenticationPrincipal AppUser currentUser
    ) {
        PageResponse<ResidentNotificationResponse> response =
                residentNotificationService.list(
                        currentUser, importantOnly, type, unreadOnly, page, size
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        response.totalElements() == 0
                                ? "Chưa có thông báo"
                                : "Lấy danh sách thông báo thành công",
                        response
                )
        );
    }

    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<MarkAllReadResponse>> markAllRead(
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Đã đánh dấu tất cả thông báo là đã đọc",
                        residentNotificationService.markAllRead(currentUser)
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ResidentNotificationResponse>> get(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Lấy chi tiết thông báo thành công",
                        residentNotificationService.get(currentUser, id)
                )
        );
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<ResidentNotificationResponse>> markRead(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Đã đánh dấu thông báo là đã đọc",
                        residentNotificationService.markRead(currentUser, id)
                )
        );
    }
}
