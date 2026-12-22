package com.corazonmio.cupido.domain.event.campaign.exception;

import java.util.UUID;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class CampaignNotFoundException extends AppException {
    public CampaignNotFoundException(UUID campaignId) {
        super(HttpStatus.NOT_FOUND, "Campaign not found: " + campaignId);
    }

    public CampaignNotFoundException(String slug) {
        super(HttpStatus.NOT_FOUND, "Campaign not found: " + slug);
    }
}
