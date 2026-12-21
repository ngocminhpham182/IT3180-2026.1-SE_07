package com.example.bluemoon.service;

import com.example.bluemoon.dto.ReceivableResponse;
import com.example.bluemoon.model.Receivable;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReceivableResponseTest {

    @Test
    void from_usesPaidAmountOfReceivable() {
        Receivable receivable = Receivable.builder()
                .id(1L)
                .amountDue(new BigDecimal("500000"))
                .paidAmount(new BigDecimal("200000"))
                .build();

        ReceivableResponse response = ReceivableResponse.from(receivable);

        assertEquals(0, new BigDecimal("200000").compareTo(response.paidAmount()));
        assertEquals(0, new BigDecimal("300000").compareTo(response.outstanding()));
    }

    @Test
    void from_treatsMissingPaidAmountAsZero() {
        Receivable receivable = Receivable.builder()
                .id(2L)
                .amountDue(new BigDecimal("500000"))
                .paidAmount(null)
                .build();

        ReceivableResponse response = ReceivableResponse.from(receivable);

        assertEquals(0, BigDecimal.ZERO.compareTo(response.paidAmount()));
        assertEquals(0, new BigDecimal("500000").compareTo(response.outstanding()));
    }
}
