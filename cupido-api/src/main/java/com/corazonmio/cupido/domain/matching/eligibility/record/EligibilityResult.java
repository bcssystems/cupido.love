package com.corazonmio.cupido.domain.matching.eligibility.record;

public record EligibilityResult(
        boolean eligible,
        String reason,
        int firstAge,
        int secondAge,
        AgeRange firstAcceptedRange,
        AgeRange secondAcceptedRange) {

    public static EligibilityResult accepted(int firstAge, int secondAge,
            AgeRange firstRange, AgeRange secondRange) {
        return new EligibilityResult(true, "ELIGIBLE", firstAge, secondAge, firstRange, secondRange);
    }

    public static EligibilityResult rejected(String reason, int firstAge, int secondAge,
            AgeRange firstRange, AgeRange secondRange) {
        return new EligibilityResult(false, reason, firstAge, secondAge, firstRange, secondRange);
    }
}
