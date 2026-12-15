package com.example.bluemoon.dto;

import java.math.BigDecimal;

public interface HouseholdListItemResponse {
    Long getId();
    String getHouseholdCode();
    Long getApartmentId();
    String getApartmentNo();
    Short getFloor();
    BigDecimal getArea();
    String getStatus();
    String getHeadName();
}
