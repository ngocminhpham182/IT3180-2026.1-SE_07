package com.example.bluemoon.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Một khoản phải thu bắt buộc, dùng để tổng hợp dư nợ theo hộ. */
public interface ReceivableDueRow {

    Long getHouseholdId();

    String getHouseholdCode();

    String getApartmentNo();

    BigDecimal getAmountDue();

    LocalDate getDueDate();
}
