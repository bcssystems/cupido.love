package com.corazonmio.cupido.domain.matching;

import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;

public record MatchingParticipant(UUID userId, Map<UUID, MatchingAnswer> answers) {
}
