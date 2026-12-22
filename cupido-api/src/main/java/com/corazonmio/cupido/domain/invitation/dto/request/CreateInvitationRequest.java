package com.corazonmio.cupido.domain.invitation.dto.request;

import java.time.Instant;
import java.util.UUID;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateInvitationRequest(
        @NotNull UUID campaignId,
        @NotNull @Future Instant expiresAt,
        @Min(1) @Max(50) int maxResponses) {
}
