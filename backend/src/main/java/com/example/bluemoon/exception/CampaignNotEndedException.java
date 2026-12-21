package com.example.bluemoon.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/** US-36 AC4: đợt chưa kết thúc, chỉ được xuất bản nháp. */
public class CampaignNotEndedException extends ApiBusinessException {

    public CampaignNotEndedException(String message, Map<String, Object> details) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "CAMPAIGN_NOT_ENDED", message, details);
    }
}
