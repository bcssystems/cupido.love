package com.corazonmio.cupido.domain.partner.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record PartnerScoreResponse(
        UUID pairId,
        UUID firstUserId,
        String firstUserName,
        BigDecimal firstScore,
        UUID secondUserId,
        String secondUserName,
        BigDecimal secondScore,
        UUID winnerUserId,
        int comparedQuestions) {
}
