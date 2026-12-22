package com.corazonmio.cupido.domain.event.campaign.dto.request;

import java.time.Instant;

import com.corazonmio.cupido.domain.event.campaign.record.UpdateCampaignCommand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateCampaignRequest(
        @NotBlank @Size(max = 150) String name,
        @NotNull Instant startsAt,
        @NotNull Instant registrationEndsAt,
        @NotNull Instant matchingClosesAt,
        @NotNull Instant twinsReleaseAt,
        @NotBlank @Size(max = 64) String timezone) {

    public UpdateCampaignCommand toCommand() {
        return new UpdateCampaignCommand(name, startsAt, registrationEndsAt,
                matchingClosesAt, twinsReleaseAt, timezone);
    }
}
