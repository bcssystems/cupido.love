package com.corazonmio.cupido.domain.matching;

import com.corazonmio.cupido.domain.questionnaire.enums.QuestionCategory;
import com.fasterxml.jackson.databind.JsonNode;

public record MatchingAnswer(QuestionCategory category, JsonNode value) {
}
