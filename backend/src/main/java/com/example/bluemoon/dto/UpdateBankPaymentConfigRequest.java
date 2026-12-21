package com.example.bluemoon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateBankPaymentConfigRequest(

        @NotBlank(message = "Mã ngân hàng không được để trống")
        @Size(max = 30, message = "Mã ngân hàng tối đa 30 ký tự")
        String bankCode,

        @NotBlank(message = "Tên ngân hàng không được để trống")
        @Size(max = 150, message = "Tên ngân hàng tối đa 150 ký tự")
        String bankName,

        @NotBlank(message = "Số tài khoản không được để trống")
        @Size(max = 50, message = "Số tài khoản tối đa 50 ký tự")
        @Pattern(
                regexp = "^[0-9A-Za-z]*$",
                message = "Số tài khoản chỉ gồm chữ số hoặc chữ cái không dấu"
        )
        String accountNumber,

        @NotBlank(message = "Tên chủ tài khoản không được để trống")
        @Size(max = 150, message = "Tên chủ tài khoản tối đa 150 ký tự")
        String accountHolder,

        // Chấp nhận URL http(s) hoặc ảnh nhúng dạng data URL (tải ảnh QR trực tiếp từ máy).
        @NotBlank(message = "Ảnh mã QR không được để trống")
        @Size(max = 1_000_000, message = "Ảnh mã QR quá lớn")
        @Pattern(
                regexp = "^$|^(https?://\\S+|data:image/(png|jpeg|webp|gif);base64,[A-Za-z0-9+/=]+)$",
                message = "Ảnh mã QR phải là đường dẫn http(s) hoặc tệp ảnh PNG/JPEG/WEBP/GIF"
        )
        String qrImageUrl
) {
}
