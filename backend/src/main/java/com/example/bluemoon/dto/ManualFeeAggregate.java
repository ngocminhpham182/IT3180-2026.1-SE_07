package com.example.bluemoon.dto;

/** Khoản thu MANUAL trong kỳ (US-28, US-29). */
public interface ManualFeeAggregate extends FeeGenerationAggregate {
    Boolean getInputRequired();
}
