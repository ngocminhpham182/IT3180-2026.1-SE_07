package com.example.bluemoon.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** US-36: thông tin lập biên bản giao nhận tiền ủng hộ chính thức. */
public record CreateDonationHandoverRequest(
        @NotNull(message = "Vui lòng chọn ngày giao nhận")
        LocalDate handoverDate,

        @NotNull(message = "Vui lòng nhập số tiền giao nhận")
        @Positive(message = "Số tiền giao nhận phải lớn hơn 0")
        BigDecimal amount,

        @NotBlank(message = "Vui lòng nhập địa điểm giao nhận")
        @Size(max = 255, message = "Địa điểm tối đa 255 ký tự")
        String location,

        @NotBlank(message = "Vui lòng nhập người đại diện bên giao")
        @Size(max = 150, message = "Tên người đại diện tối đa 150 ký tự")
        String delivererRepresentative,

        @NotBlank(message = "Vui lòng nhập chức vụ người đại diện bên giao")
        @Size(max = 100, message = "Chức vụ tối đa 100 ký tự")
        String delivererPosition,

        @NotBlank(message = "Vui lòng nhập đơn vị nhận")
        @Size(max = 255, message = "Tên đơn vị nhận tối đa 255 ký tự")
        String receiverOrganization,

        @NotBlank(message = "Vui lòng nhập người đại diện bên nhận")
        @Size(max = 150, message = "Tên người đại diện tối đa 150 ký tự")
        String receiverRepresentative,

        @NotBlank(message = "Vui lòng nhập chức vụ người đại diện bên nhận")
        @Size(max = 100, message = "Chức vụ tối đa 100 ký tự")
        String receiverPosition,

        @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
        String receiverPhone,

        @Valid
        @Size(max = 5, message = "Tối đa 5 người chứng kiến")
        List<Witness> witnesses,

        @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
        String note
) {

    public record Witness(
            @NotBlank(message = "Vui lòng nhập họ tên người chứng kiến")
            @Size(max = 150, message = "Họ tên tối đa 150 ký tự")
            String fullName,

            @NotBlank(message = "Vui lòng nhập chức vụ người chứng kiến")
            @Size(max = 100, message = "Chức vụ tối đa 100 ký tự")
            String position
    ) {
    }
}
