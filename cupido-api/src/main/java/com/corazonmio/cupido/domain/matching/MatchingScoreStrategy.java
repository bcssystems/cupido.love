package com.corazonmio.cupido.domain.matching;

import com.corazonmio.cupido.domain.matching.entity.DirectionalScore;

public interface MatchingScoreStrategy {
    DirectionalScore score(MatchingParticipant source, MatchingParticipant target);
}
