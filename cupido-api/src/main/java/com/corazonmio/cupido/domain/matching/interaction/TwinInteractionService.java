package com.corazonmio.cupido.domain.matching.interaction;

import java.util.List;
import java.util.UUID;

import com.corazonmio.cupido.domain.matching.dto.response.TwinResponse;

public interface TwinInteractionService {
    List<TwinResponse> listReleasedTwins(UUID userId, UUID campaignId);
    void block(UUID userId, UUID matchId);
    void report(UUID userId, UUID matchId, String reason);
    void rate(UUID userId, UUID matchId, short rating);
}
