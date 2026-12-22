package com.corazonmio.cupido.domain.invitation.dto.response;

import java.time.Instant;

import com.corazonmio.cupido.domain.invitation.entity.Invitation;

public record InvitationPreviewResponse(
        String ownerDisplayName,
        String campaignName,
        String campaignSlug,
        Instant expiresAt,
        int remainingResponses) {

    public static InvitationPreviewResponse from(Invitation invitation) {
        return new InvitationPreviewResponse(
                invitation.getOwner().getDisplayName(),
                invitation.getCampaign().getName(),
                invitation.getCampaign().getSlug(),
                invitation.getExpiresAt(),
                invitation.getMaxResponses() - invitation.getResponseCount());
    }
}
