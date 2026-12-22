package com.corazonmio.cupido.domain.invitation.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.corazonmio.cupido.domain.invitation.entity.Invitation;

public record InvitationResponse(
        UUID invitationId,
        UUID campaignId,
        String campaignSlug,
        Instant expiresAt,
        int maxResponses,
        int responseCount,
        boolean revoked,
        String invitationUrl) {

    public static InvitationResponse from(Invitation invitation, String invitationUrl) {
        return new InvitationResponse(
                invitation.getInvitationId(),
                invitation.getCampaign().getCampaignId(),
                invitation.getCampaign().getSlug(),
                invitation.getExpiresAt(),
                invitation.getMaxResponses(),
                invitation.getResponseCount(),
                invitation.getRevokedAt() != null,
                invitationUrl);
    }

    public static InvitationResponse withoutToken(Invitation invitation) {
        return from(invitation, null);
    }
}
