package com.example.bluemoon.exception;

import lombok.Getter;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Getter
public class CampaignClosedException extends RuntimeException {

    private final Long campaignId;
    private final String status;
    private final LocalDate endDate;

    public CampaignClosedException(Long campaignId, String status, LocalDate endDate) {
        super("Đợt vận động đã đóng, không tiếp nhận thêm đóng góp");
        this.campaignId = campaignId;
        this.status = status;
        this.endDate = endDate;
    }

    public Map<String, Object> toDetails() {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("campaignId", campaignId);
        details.put("status", status);
        if (endDate != null) {
            details.put("endDate", endDate);
        }
        return details;
    }
}
