package com.example.bluemoon.dto;

import com.example.bluemoon.model.enums.DonationCampaignStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateDonationCampaignStatusRequest(
        @NotNull(message = "Trạng thái không được để trống")
        DonationCampaignStatus status
) {
}
