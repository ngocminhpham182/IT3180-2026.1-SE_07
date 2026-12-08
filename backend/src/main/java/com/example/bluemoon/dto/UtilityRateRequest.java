package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.PricingModel;
import com.example.bluemoon.model.enums.UtilityInputMode;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

/** US-29: cấu hình một loại dịch vụ thu hộ (PUT /utility-rates/{serviceType}). */
public record UtilityRateRequest(
        @NotNull(message = "Vui lòng chọn danh mục phí")
        Long feeCategoryId,

        @Size(max = 150, message = "Tên nhà cung cấp tối đa 150 ký tự")
        String providerName,

        @NotNull(message = "Vui lòng chọn cách nhập")
        UtilityInputMode inputMode,

        PricingModel pricingModel,

        @DecimalMin(value = "0", message = "Đơn giá không được âm")
        BigDecimal unitPrice,

        @Size(max = 20, message = "Đơn vị tính tối đa 20 ký tự")
        String unitLabel,

        @DecimalMin(value = "0", message = "Thuế suất từ 0 đến 100")
        @DecimalMax(value = "100", message = "Thuế suất từ 0 đến 100")
        BigDecimal vatRate,

        List<Tier> tiers,

        Boolean isActive
) {
    public record Tier(BigDecimal fromUnit, BigDecimal toUnit, BigDecimal unitPrice) {
    }
}
