package com.corazonmio.cupido.domain.partner.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.corazonmio.cupido.domain.partner.entity.PartnerPair;
import com.corazonmio.cupido.domain.partner.enums.PartnerPairStatus;

public record PartnerPairResponse(
        UUID pairId,
        UUID ownerUserId,
        UUID partnerUserId,
        PartnerPairStatus status,
        Instant expiresAt,
        Instant linkedAt,
        String invitationCode) {

    public static PartnerPairResponse from(PartnerPair pair, String invitationCode) {
        return new PartnerPairResponse(
                pair.getPairId(),
                pair.getOwner().getUserId(),
                pair.getPartner() == null ? null : pair.getPartner().getUserId(),
                pair.getStatus(),
                pair.getExpiresAt(),
                pair.getLinkedAt(),
                invitationCode);
    }

    public static PartnerPairResponse withoutCode(PartnerPair pair) {
        return from(pair, null);
    }
}
