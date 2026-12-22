package com.corazonmio.cupido.domain.matching;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.corazonmio.cupido.domain.matching.entity.DirectionalScore;
import com.corazonmio.cupido.domain.questionnaire.enums.QuestionCategory;
import com.fasterxml.jackson.databind.JsonNode;

@Component
public class WeightedMatchingScoreStrategy implements MatchingScoreStrategy {
    private static final BigDecimal PERSONALITY_WEIGHT = new BigDecimal("0.25");
    private static final BigDecimal VALUES_WEIGHT = new BigDecimal("0.25");
    private static final BigDecimal INTERESTS_WEIGHT = new BigDecimal("0.20");
    private static final BigDecimal EXPECTATIONS_WEIGHT = new BigDecimal("0.15");
    private static final BigDecimal LIFESTYLE_WEIGHT = new BigDecimal("0.10");
    private static final BigDecimal DATING_WEIGHT = new BigDecimal("0.05");

    @Override
    public DirectionalScore score(MatchingParticipant source, MatchingParticipant target) {
        BigDecimal personality = categoryScore(source, target, QuestionCategory.PERSONALITY);
        BigDecimal values = categoryScore(source, target, QuestionCategory.VALUES);
        BigDecimal interests = categoryScore(source, target, QuestionCategory.INTERESTS);
        BigDecimal expectations = categoryScore(source, target, QuestionCategory.ROMANTIC_EXPECTATIONS);
        BigDecimal lifestyle = categoryScore(source, target, QuestionCategory.LIFESTYLE);
        BigDecimal dating = categoryScore(source, target, QuestionCategory.DATING_PREFERENCES);
        BigDecimal total = personality.multiply(PERSONALITY_WEIGHT)
                .add(values.multiply(VALUES_WEIGHT))
                .add(interests.multiply(INTERESTS_WEIGHT))
                .add(expectations.multiply(EXPECTATIONS_WEIGHT))
                .add(lifestyle.multiply(LIFESTYLE_WEIGHT))
                .add(dating.multiply(DATING_WEIGHT))
                .setScale(2, RoundingMode.HALF_UP);
        return new DirectionalScore(personality, values, interests, expectations, lifestyle, dating, total);
    }

    private BigDecimal categoryScore(MatchingParticipant source, MatchingParticipant target,
            QuestionCategory category) {
        List<BigDecimal> similarities = new ArrayList<>();
        for (Map.Entry<java.util.UUID, MatchingAnswer> entry : source.answers().entrySet()) {
            MatchingAnswer targetAnswer = target.answers().get(entry.getKey());
            if (targetAnswer != null && targetAnswer.category() == category) {
                similarities.add(similarity(entry.getValue().value(), targetAnswer.value()));
            }
        }
        if (similarities.isEmpty()) return BigDecimal.ZERO.setScale(2);
        BigDecimal total = similarities.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return total.divide(BigDecimal.valueOf(similarities.size()), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal similarity(JsonNode first, JsonNode second) {
        if (first == null || second == null) return BigDecimal.ZERO.setScale(2);
        if (first.isNumber() && second.isNumber()) {
            BigDecimal difference = first.decimalValue().subtract(second.decimalValue()).abs();
            return BigDecimal.ONE.subtract(difference.divide(BigDecimal.valueOf(4), 4, RoundingMode.HALF_UP))
                    .max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        }
        if (first.isArray() && second.isArray()) {
            java.util.Set<JsonNode> firstSet = new java.util.HashSet<>();
            java.util.Set<JsonNode> secondSet = new java.util.HashSet<>();
            first.forEach(firstSet::add);
            second.forEach(secondSet::add);
            java.util.Set<JsonNode> union = new java.util.HashSet<>(firstSet);
            union.addAll(secondSet);
            java.util.Set<JsonNode> intersection = new java.util.HashSet<>(firstSet);
            intersection.retainAll(secondSet);
            return union.isEmpty() ? BigDecimal.ZERO.setScale(2)
                    : BigDecimal.valueOf(intersection.size())
                            .divide(BigDecimal.valueOf(union.size()), 2, RoundingMode.HALF_UP);
        }
        return Objects.equals(first, second) ? BigDecimal.ONE.setScale(2) : BigDecimal.ZERO.setScale(2);
    }
}
