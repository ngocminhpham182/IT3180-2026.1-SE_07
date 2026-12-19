package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.RepairCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

/** US-31: cư dân gửi yêu cầu sửa chữa. Người gửi, hộ và thời điểm gửi do server gán. */
public record CreateRepairRequest(
        @NotNull(message = "Vui lòng chọn hạng mục")
        RepairCategory category,
        @Size(max = 200, message = "Tiêu đề tối đa 200 ký tự")
        String title,
        @NotBlank(message = "Mô tả sự cố không được để trống")
        @Size(max = 5000, message = "Mô tả tối đa 5000 ký tự")
        String description,
        @NotBlank(message = "Vị trí xảy ra sự cố không được để trống")
        @Size(max = 200, message = "Vị trí tối đa 200 ký tự")
        String location,
        LocalDateTime occurredAt,
        @Size(max = 5, message = "Tối đa 5 tệp đính kèm")
        List<String> attachmentUrls,
        /** Mã ảnh đã tải lên trước qua POST /me/repair-requests/attachments. */
        @Size(max = 5, message = "Tối đa 5 ảnh đính kèm")
        List<Long> attachmentIds
) {
}
