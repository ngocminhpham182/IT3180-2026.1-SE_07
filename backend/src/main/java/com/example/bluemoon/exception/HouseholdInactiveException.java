package com.example.bluemoon.exception;

public class HouseholdInactiveException extends RuntimeException {

    private final Long householdId;

    public HouseholdInactiveException() {
        super("Hộ gia đình không hoạt động");
        this.householdId = null;
    }

    public HouseholdInactiveException(Long householdId) {
        super("Hộ gia đình đã ngừng hoạt động");
        this.householdId = householdId;
    }

    public Long getHouseholdId() {
        return householdId;
    }
}
