package com.corazonmio.cupido.domain.event.campaign.dto.request;

import java.time.Instant;

import com.corazonmio.cupido.domain.event.campaign.record.CreateCampaignCommand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateCampaignRequest(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 100) String slug,
        @NotNull Instant startsAt,
        @NotNull Instant registrationEndsAt,
        @NotNull Instant matchingClosesAt,
        @NotNull Instant twinsReleaseAt,
        @NotBlank @Size(max = 64) String timezone) {

    public CreateCampaignCommand toCommand() {
        return new CreateCampaignCommand(name, slug, startsAt, registrationEndsAt,
                matchingClosesAt, twinsReleaseAt, timezone);
    }
}
