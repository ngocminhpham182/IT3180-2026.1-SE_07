package com.example.bluemoon.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ApartmentResponse(
        Long id,
        String apartmentNo,
        Short floor,
        BigDecimal area,
        boolean occupied,
        Long householdId,
        String householdCode,
        Instant createdAt,
        Instant updatedAt
) {
}
