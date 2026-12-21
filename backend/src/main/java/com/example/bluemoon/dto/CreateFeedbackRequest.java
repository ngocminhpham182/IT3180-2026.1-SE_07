package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.FeedbackType;
import com.example.bluemoon.model.enums.ServiceCategory;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** US-33: gửi góp ý, phản ánh hoặc đánh giá dịch vụ. Người gửi và thời gian gửi do server gán. */
public record CreateFeedbackRequest(
        @NotNull(message = "Vui lòng chọn loại góp ý")
        FeedbackType feedbackType,

        @NotNull(message = "Vui lòng chọn hạng mục dịch vụ")
        ServiceCategory category,

        @Min(value = 1, message = "Điểm đánh giá từ 1 đến 5")
        @Max(value = 5, message = "Điểm đánh giá từ 1 đến 5")
        Integer rating,

        @Size(max = 200, message = "Tiêu đề tối đa 200 ký tự")
        String title,

        @NotBlank(message = "Nội dung góp ý không được để trống")
        @Size(max = 5000, message = "Nội dung góp ý tối đa 5000 ký tự")
        String content,

        @Size(max = 5, message = "Tối đa 5 tệp đính kèm")
        List<String> attachmentUrls
) {
}
