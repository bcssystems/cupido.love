package com.corazonmio.cupido.domain.matching.eligibility.record;

public record AgeRange(int minimum, Integer maximum) {
    public boolean contains(int age) {
        return age >= minimum && (maximum == null || age <= maximum);
    }
}
