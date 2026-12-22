package com.corazonmio.cupido.domain.matching.eligibility;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AgeRangePolicyTests {
    private final AgeRangePolicy policy = new AgeRangePolicy();

    @Test
    void returnsSuggestedRangeForEachAgeBand() {
        assertTrue(policy.matchingRangeFor(18).contains(22));
        assertTrue(policy.matchingRangeFor(23).contains(27));
        assertTrue(policy.matchingRangeFor(35).contains(45));
        assertTrue(policy.matchingRangeFor(60).contains(100));
        assertFalse(policy.matchingRangeFor(18).contains(23));
    }

    @Test
    void rejectsUnderageParticipants() {
        assertFalse(policy.matchingRangeFor(17).contains(18));
    }
}
