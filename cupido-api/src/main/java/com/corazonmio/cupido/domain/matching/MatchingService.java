package com.corazonmio.cupido.domain.matching;

import java.time.LocalDate;
import java.util.UUID;

import com.corazonmio.cupido.domain.matching.entity.MatchingResult;

public interface MatchingService {
    MatchingResult calculatePair(UUID campaignId, UUID firstUserId, UUID secondUserId, LocalDate referenceDate);
    int calculateCampaign(UUID campaignId, LocalDate referenceDate);
}
