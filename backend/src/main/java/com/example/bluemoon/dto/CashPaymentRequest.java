package com.example.bluemoon.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CashPaymentRequest(
        @NotNull(message = "Hộ gia đình không được để trống")
        @Positive(message = "ID hộ gia đình không hợp lệ")
        Long householdId,

        @NotNull(message = "Ngày thu tiền không được để trống")
        LocalDate paymentDate,

        @Size(max = 500, message = "Ghi chú không được vượt quá 500 ký tự")
        String note,

        @NotEmpty(message = "Danh sách khoản thu không được để trống")
        @Valid
        List<Item> items
) {
    public record Item(
            @NotNull(message = "ID khoản phải thu không được để trống")
            @Positive(message = "ID khoản phải thu không hợp lệ")
            Long receivableId,

            @NotNull(message = "Số tiền thu không được để trống")
            @DecimalMin(value = "1", message = "Số tiền thu phải lớn hơn 0")
            BigDecimal amount,

            @NotNull(message = "Phiên bản khoản thu không được để trống")
            Long expectedVersion
    ) {
    }
}
