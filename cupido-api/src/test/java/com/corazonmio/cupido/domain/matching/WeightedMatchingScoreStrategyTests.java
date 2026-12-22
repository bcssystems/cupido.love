package com.corazonmio.cupido.domain.matching;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.corazonmio.cupido.domain.questionnaire.enums.QuestionCategory;
import com.fasterxml.jackson.databind.ObjectMapper;

class WeightedMatchingScoreStrategyTests {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final WeightedMatchingScoreStrategy strategy = new WeightedMatchingScoreStrategy();

    @Test
    void appliesTheConfiguredWeightsToACompleteIdenticalQuestionnaire() throws Exception {
        MatchingParticipant first = participant("1");
        MatchingParticipant second = participant("2");

        var score = strategy.score(first, second);

        assertEquals("100.00", score.personality().toPlainString());
        assertEquals("100.00", score.values().toPlainString());
        assertEquals("100.00", score.total().toPlainString());
    }

    @Test
    void averagesNumericAnswersWithinTheCategory() throws Exception {
        UUID firstQuestion = UUID.randomUUID();
        UUID secondQuestion = UUID.randomUUID();
        MatchingParticipant first = new MatchingParticipant(UUID.randomUUID(), Map.of(
                firstQuestion, new MatchingAnswer(QuestionCategory.PERSONALITY, objectMapper.readTree("1")),
                secondQuestion, new MatchingAnswer(QuestionCategory.PERSONALITY, objectMapper.readTree("5"))));
        MatchingParticipant second = new MatchingParticipant(UUID.randomUUID(), Map.of(
                firstQuestion, new MatchingAnswer(QuestionCategory.PERSONALITY, objectMapper.readTree("1")),
                secondQuestion, new MatchingAnswer(QuestionCategory.PERSONALITY, objectMapper.readTree("1"))));

        assertEquals("50.00", strategy.score(first, second).personality().toPlainString());
    }

    private MatchingParticipant participant(String suffix) throws Exception {
        return new MatchingParticipant(UUID.nameUUIDFromBytes(suffix.getBytes()), Map.of(
                UUID.nameUUIDFromBytes("personality".getBytes()),
                        new MatchingAnswer(QuestionCategory.PERSONALITY, objectMapper.readTree("\"same\"")),
                UUID.nameUUIDFromBytes("values".getBytes()),
                        new MatchingAnswer(QuestionCategory.VALUES, objectMapper.readTree("\"same\"")),
                UUID.nameUUIDFromBytes("interests".getBytes()),
                        new MatchingAnswer(QuestionCategory.INTERESTS, objectMapper.readTree("[\"music\"]")),
                UUID.nameUUIDFromBytes("expectations".getBytes()),
                        new MatchingAnswer(QuestionCategory.ROMANTIC_EXPECTATIONS, objectMapper.readTree("1")),
                UUID.nameUUIDFromBytes("lifestyle".getBytes()),
                        new MatchingAnswer(QuestionCategory.LIFESTYLE, objectMapper.readTree("true")),
                UUID.nameUUIDFromBytes("dating".getBytes()),
                        new MatchingAnswer(QuestionCategory.DATING_PREFERENCES, objectMapper.readTree("{\"x\":1}"))));
    }
}
