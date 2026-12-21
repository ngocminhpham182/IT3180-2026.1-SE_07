package com.example.bluemoon.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.dto.RepairStatusRequest;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.RepairCategory;
import com.example.bluemoon.model.enums.RepairStatus;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.RepairRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** US-32: Ban quản trị / Kế toán tiếp nhận và cập nhật tiến độ xử lý yêu cầu sửa chữa. */
@CrossOrigin
@RestController
@RequestMapping("/repair-requests")
@RequiredArgsConstructor
public class RepairRequestController {

    private final RepairRequestService repairRequestService;

    @GetMapping
    public ApiResponse<PageResponse<Map<String, Object>>> list(
            @RequestParam(required = false) RepairStatus status,
            @RequestParam(required = false) RepairCategory category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return ApiResponse.success(
                "Lấy danh sách yêu cầu sửa chữa thành công",
                repairRequestService.listAll(status, category, keyword, page, size)
        );
    }

    @GetMapping("/{id:[0-9]+}")
    public ApiResponse<Map<String, Object>> get(@PathVariable Long id) {
        return ApiResponse.success(
                "Lấy chi tiết yêu cầu sửa chữa thành công", repairRequestService.getForStaff(id));
    }

    @PatchMapping("/{id:[0-9]+}/status")
    public ApiResponse<Map<String, Object>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody RepairStatusRequest request,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ApiResponse.success(
                "Đã cập nhật trạng thái yêu cầu sửa chữa",
                repairRequestService.updateStatus(id, request, currentUser)
        );
    }

    @GetMapping("/attachments/{attachmentId:[0-9]+}")
    public ResponseEntity<byte[]> attachment(
            @PathVariable Long attachmentId,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        RepairRequestService.AttachmentContent file =
                repairRequestService.loadAttachment(attachmentId, currentUser, true);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .header("X-Content-Type-Options", "nosniff")
                .header("Cache-Control", "private, max-age=3600")
                .body(file.content());
    }
}
