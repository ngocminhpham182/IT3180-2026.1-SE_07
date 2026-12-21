package com.example.bluemoon.controller;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;
import com.example.bluemoon.dto.CreateRepairRequest;
import com.example.bluemoon.dto.PageResponse;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.RepairCategory;
import com.example.bluemoon.model.enums.RepairStatus;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.RepairRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** US-31: cư dân gửi yêu cầu sửa chữa và theo dõi trạng thái xử lý của chính mình. */
@CrossOrigin
@RestController
@RequestMapping("/me/repair-requests")
@RequiredArgsConstructor
public class MeRepairRequestController {

    private final RepairRequestService repairRequestService;

    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> create(
            @Valid @RequestBody CreateRepairRequest request,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Gửi yêu cầu sửa chữa thành công",
                        repairRequestService.create(request, currentUser))
        );
    }

    @GetMapping
    public ApiResponse<PageResponse<Map<String, Object>>> list(
            @RequestParam(required = false) RepairStatus status,
            @RequestParam(required = false) RepairCategory category,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ApiResponse.success(
                "Lấy danh sách yêu cầu sửa chữa của bạn thành công",
                repairRequestService.listMine(currentUser, status, category, page, size)
        );
    }

    @GetMapping("/{id:[0-9]+}")
    public ApiResponse<Map<String, Object>> get(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ApiResponse.success(
                "Lấy chi tiết yêu cầu sửa chữa thành công", repairRequestService.getMine(id, currentUser));
    }

    /** Tải một ảnh sự cố (JPG, PNG, WEBP, tối đa 5 MB); trả về mã ảnh để gửi kèm yêu cầu. */
    @PostMapping(value = "/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Map<String, Object>>> upload(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Tải ảnh lên thành công",
                        repairRequestService.uploadAttachment(file, currentUser))
        );
    }

    @GetMapping("/attachments/{attachmentId:[0-9]+}")
    public ResponseEntity<byte[]> attachment(
            @PathVariable Long attachmentId,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        RepairRequestService.AttachmentContent file =
                repairRequestService.loadAttachment(attachmentId, currentUser, false);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .header("X-Content-Type-Options", "nosniff")
                .header("Cache-Control", "private, max-age=3600")
                .body(file.content());
    }
}
