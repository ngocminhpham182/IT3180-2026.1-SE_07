package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.UtilityServiceType;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * US-29: nhập/cập nhật theo lô khoản thu hộ của một kỳ.
 * <p>
 * Các trường số ({@code amount}, {@code quantity}, {@code previousIndex}, {@code currentIndex})
 * khai báo kiểu Object để giá trị không phải số (ví dụ "abc") vẫn tới được tầng service và
 * được báo lỗi theo đúng khóa {@code items[i].field} (AC2) thay vì lỗi phân tích JSON chung.
 */
public record UtilityChargeBatchRequest(
        @NotNull(message = "Vui lòng chọn loại dịch vụ")
        UtilityServiceType serviceType,

        @NotEmpty(message = "Danh sách khoản thu hộ không được rỗng")
        @Size(max = 500, message = "Mỗi lần lưu tối đa 500 hộ")
        List<Item> items
) {
    public record Item(
            Long householdId,
            Object amount,
            Object quantity,
            Object previousIndex,
            Object currentIndex,
            String providerReference,
            String note,
            Long expectedVersion
    ) {
    }
}
