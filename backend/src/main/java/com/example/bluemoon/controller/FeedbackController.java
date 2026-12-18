package com.example.bluemoon.controller;

import com.example.bluemoon.dto.FeedbackRespondRequest;
import com.example.bluemoon.dto.FeedbackStatusRequest;
import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.FeedbackStatus;
import com.example.bluemoon.model.enums.FeedbackType;
import com.example.bluemoon.model.enums.ServiceCategory;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.FeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

/** US-33: Ban quản trị xem đầy đủ góp ý, thống kê, phản hồi và đổi trạng thái xử lý. */
@CrossOrigin
@RestController
@RequestMapping("/feedbacks")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    @GetMapping
    public ApiResponse<PageResponse<Map<String, Object>>> list(
            @RequestParam(required = false) FeedbackStatus status,
            @RequestParam(required = false) FeedbackType feedbackType,
            @RequestParam(required = false) ServiceCategory category,
            @RequestParam(required = false) String senderRole,
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) Integer maxRating,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return ApiResponse.success(
                "Lấy danh sách góp ý thành công",
                feedbackService.listAll(status, feedbackType, category, senderRole, rating, maxRating,
                        fromDate, toDate, keyword, page, size)
        );
    }

    @GetMapping("/statistics")
    public ApiResponse<Map<String, Object>> statistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate
    ) {
        return ApiResponse.success("Lấy thống kê góp ý thành công", feedbackService.statistics(fromDate, toDate));
    }

    @GetMapping("/{id:[0-9]+}")
    public ApiResponse<Map<String, Object>> get(@PathVariable Long id) {
        return ApiResponse.success("Lấy chi tiết góp ý thành công", feedbackService.getForAdmin(id));
    }

    @PostMapping("/{id:[0-9]+}/responses")
    public ResponseEntity<ApiResponse<Map<String, Object>>> respond(
            @PathVariable Long id,
            @Valid @RequestBody FeedbackRespondRequest request,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Đã gửi phản hồi", feedbackService.respond(id, request, currentUser))
        );
    }

    @PatchMapping("/{id:[0-9]+}/status")
    public ApiResponse<Map<String, Object>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody FeedbackStatusRequest request,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ApiResponse.success(
                "Đã cập nhật trạng thái góp ý",
                feedbackService.updateStatus(id, request, currentUser)
        );
    }
}
