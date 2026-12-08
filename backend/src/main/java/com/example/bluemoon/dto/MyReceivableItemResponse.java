package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.CalculationMethod;
import com.example.bluemoon.model.enums.FeeKind;
import com.example.bluemoon.model.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MyReceivableItemResponse(
        Long receivableId,
        Long billingPeriodId,
        String billingPeriodName,
        String feeName,
        FeeKind feeKind,
        CalculationMethod calculationMethod,
        BigDecimal quantity,
        BigDecimal unitPriceApplied,
        BigDecimal amountDue,
        BigDecimal paidAmount,
        BigDecimal outstandingAmount,
        LocalDate dueDate,
        PaymentStatus status,
        boolean isOverdue
) {
}
