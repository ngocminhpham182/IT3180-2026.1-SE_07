package com.example.bluemoon.controller;

import com.example.bluemoon.dto.UtilityChargeBatchRequest;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.enums.UtilityServiceType;
import com.example.bluemoon.response.ApiResponse;
import com.example.bluemoon.service.ParkingBillingService;
import com.example.bluemoon.service.UtilityChargeService;
import com.example.bluemoon.service.UtilityImportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/** US-29: nhập khoản thu hộ điện, nước, internet, gửi xe theo kỳ thu. */
@CrossOrigin
@RestController
@RequestMapping("/billing-periods/{id}/utility-charges")
@RequiredArgsConstructor
public class UtilityChargeController {

    private final UtilityChargeService utilityChargeService;
    private final UtilityImportService utilityImportService;
    private final ParkingBillingService parkingBillingService;

    @GetMapping
    public ApiResponse<Map<String, Object>> list(
            @PathVariable Long id,
            @RequestParam(required = false) UtilityServiceType serviceType,
            @RequestParam(required = false) String entryStatus,
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return ApiResponse.success(
                "Lấy danh sách khoản thu hộ thành công",
                utilityChargeService.list(id, serviceType, entryStatus, floor, keyword, page, size)
        );
    }

    @PutMapping
    public ApiResponse<Map<String, Object>> save(
            @PathVariable Long id,
            @Valid @RequestBody UtilityChargeBatchRequest request,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        Map<String, Object> data = utilityChargeService.saveBatch(id, request, currentUser);
        return ApiResponse.success(
                "Đã lưu " + data.get("savedCount") + " khoản thu hộ và cập nhật phần thu của hộ trong kỳ "
                        + data.get("billingPeriodCode"),
                data
        );
    }

    /** US-28: lập khoản thu hộ gửi xe của kỳ từ danh sách xe đang gửi (ACTIVE). */
    @PostMapping("/parking/generate")
    public ApiResponse<Map<String, Object>> generateParking(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        Map<String, Object> data = parkingBillingService.generate(id, currentUser);
        return ApiResponse.success(
                "Đã lập phí gửi xe kỳ " + data.get("billingPeriodCode") + ": thêm " + data.get("createdCount")
                        + ", cập nhật " + data.get("updatedCount") + ", giữ nguyên " + data.get("unchangedCount")
                        + ", bỏ qua " + data.get("skippedPaidCount") + " khoản đã có tiền nộp",
                data
        );
    }

    @DeleteMapping("/{chargeId}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @PathVariable Long chargeId) {
        utilityChargeService.delete(id, chargeId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/import-template")
    public ResponseEntity<byte[]> importTemplate(
            @PathVariable Long id,
            @RequestParam(required = false) UtilityServiceType serviceType
    ) {
        return utilityImportService.template(id, serviceType).toResponse();
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Map<String, Object>> importFile(
            @PathVariable Long id,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @RequestParam(required = false) UtilityServiceType serviceType,
            @RequestParam(defaultValue = "false") boolean dryRun,
            @AuthenticationPrincipal AppUser currentUser
    ) {
        Map<String, Object> data = utilityImportService.importFile(id, file, serviceType, dryRun, currentUser);
        return ApiResponse.success(
                (dryRun ? "Kiểm tra file hoàn tất: " : "Import hoàn tất: ")
                        + data.get("successCount") + " dòng thành công, "
                        + data.get("failedCount") + " dòng lỗi",
                data
        );
    }

    @GetMapping("/summary")
    public ApiResponse<Map<String, Object>> summary(@PathVariable Long id) {
        return ApiResponse.success("Lấy tổng hợp thu hộ thành công", utilityChargeService.summary(id));
    }
}
