package com.corazonmio.cupido.domain.matching.eligibility;

import org.springframework.stereotype.Component;

import com.corazonmio.cupido.domain.matching.eligibility.record.AgeRange;

@Component
public class AgeRangePolicy {
    public static final int MINIMUM_AGE = 18;

    public AgeRange matchingRangeFor(int age) {
        if (age < 18) return new AgeRange(18, 17);
        if (age <= 20) return new AgeRange(18, 22);
        if (age <= 24) return new AgeRange(18, 27);
        if (age <= 29) return new AgeRange(22, 33);
        if (age <= 39) return new AgeRange(25, 45);
        if (age <= 49) return new AgeRange(33, 55);
        if (age <= 59) return new AgeRange(40, 65);
        return new AgeRange(50, null);
    }
}
