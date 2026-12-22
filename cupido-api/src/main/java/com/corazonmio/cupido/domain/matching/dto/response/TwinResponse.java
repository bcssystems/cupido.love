package com.corazonmio.cupido.domain.matching.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.corazonmio.cupido.domain.matching.entity.MatchingResult;
import com.corazonmio.cupido.domain.profile.entity.UserProfile;
import com.corazonmio.cupido.domain.profile.enums.GenderIdentity;

public record TwinResponse(
        UUID matchId,
        UUID userId,
        String displayName,
        String city,
        String country,
        GenderIdentity genderIdentity,
        BigDecimal finalScore,
        Instant releasedAt,
        String instagramUsername) {

    public static TwinResponse from(MatchingResult match, UserProfile counterpart, String instagramUsername) {
        return new TwinResponse(
                match.getMatchId(),
                counterpart.getUser().getUserId(),
                counterpart.getUser().getDisplayName(),
                counterpart.getCity(),
                counterpart.getCountry(),
                counterpart.getGenderIdentity(),
                match.getFinalScore(),
                match.getReleasedAt(),
                instagramUsername);
    }
}
