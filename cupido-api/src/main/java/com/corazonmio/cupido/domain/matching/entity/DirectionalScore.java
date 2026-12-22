package com.corazonmio.cupido.domain.matching.entity;

import java.math.BigDecimal;

public record DirectionalScore(
        BigDecimal personality,
        BigDecimal values,
        BigDecimal interests,
        BigDecimal expectations,
        BigDecimal lifestyle,
        BigDecimal datingPreferences,
        BigDecimal total) {
}
