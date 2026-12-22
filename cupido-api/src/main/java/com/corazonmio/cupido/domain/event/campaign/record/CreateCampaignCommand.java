package com.corazonmio.cupido.domain.event.campaign.record;

import java.time.Instant;

public record CreateCampaignCommand(
        String name,
        String slug,
        Instant startsAt,
        Instant registrationEndsAt,
        Instant matchingClosesAt,
        Instant twinsReleaseAt,
        String timezone) {
}
