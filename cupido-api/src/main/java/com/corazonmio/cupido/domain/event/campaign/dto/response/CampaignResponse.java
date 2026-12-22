package com.corazonmio.cupido.domain.event.campaign.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.corazonmio.cupido.domain.event.campaign.entity.Campaign;
import com.corazonmio.cupido.domain.event.campaign.enums.CampaignStatus;

public record CampaignResponse(
        UUID campaignId,
        String name,
        String slug,
        Instant startsAt,
        Instant registrationEndsAt,
        Instant matchingClosesAt,
        Instant twinsReleaseAt,
        String timezone,
        CampaignStatus status) {

    public static CampaignResponse from(Campaign campaign) {
        return new CampaignResponse(
                campaign.getCampaignId(), campaign.getName(), campaign.getSlug(),
                campaign.getStartsAt(), campaign.getRegistrationEndsAt(),
                campaign.getMatchingClosesAt(), campaign.getTwinsReleaseAt(),
                campaign.getTimezone(), campaign.getStatus());
    }
}
