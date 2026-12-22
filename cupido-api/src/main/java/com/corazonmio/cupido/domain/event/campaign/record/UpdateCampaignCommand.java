package com.corazonmio.cupido.domain.event.campaign.record;

import java.time.Instant;

public record UpdateCampaignCommand(
        String name,
        Instant startsAt,
        Instant registrationEndsAt,
        Instant matchingClosesAt,
        Instant twinsReleaseAt,
        String timezone) {
}
