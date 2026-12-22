package com.corazonmio.cupido.domain.event.campaign.dto.request;

import com.corazonmio.cupido.domain.event.campaign.enums.CampaignStatus;

import jakarta.validation.constraints.NotNull;

public record CampaignTransitionRequest(@NotNull CampaignStatus status) {
}
