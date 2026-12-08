package com.example.bluemoon.controller;

import com.example.bluemoon.dto.CreateFeedbackRequest;
import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.FeedbackStatus;
import com.example.bluemoon.model.enums.FeedbackType;
import com.example.bluemoon.model.enums.ServiceCategory;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.FeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * US-33: người dùng gửi và xem lại góp ý của chính mình.
 * Không có PUT/PATCH/DELETE: nội dung góp ý đã gửi không sửa được (AC5).
 */
@CrossOrigin
@RestController
@RequestMapping("/me/feedbacks")
@RequiredArgsConstructor
public class MeFeedbackController {

    private final FeedbackService feedbackService;

    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> create(
            @Valid @RequestBody CreateFeedbackRequest request,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Gửi góp ý thành công", feedbackService.create(request, currentUser))
        );
    }

    @GetMapping
    public ApiResponse<PageResponse<Map<String, Object>>> list(
            @RequestParam(required = false) FeedbackStatus status,
            @RequestParam(required = false) FeedbackType feedbackType,
            @RequestParam(required = false) ServiceCategory category,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ApiResponse.success(
                "Lấy danh sách góp ý của bạn thành công",
                feedbackService.listMine(currentUser, status, feedbackType, category, page, size)
        );
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> get(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ApiResponse.success("Lấy chi tiết góp ý thành công", feedbackService.getMine(id, currentUser));
    }
}
