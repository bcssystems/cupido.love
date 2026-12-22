package com.corazonmio.cupido.domain.matching.eligibility;

import java.time.LocalDate;
import java.time.Period;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.corazonmio.cupido.domain.matching.eligibility.record.AgeRange;
import com.corazonmio.cupido.domain.matching.eligibility.record.EligibilityResult;
import com.corazonmio.cupido.domain.profile.entity.UserProfile;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MatchingEligibilityServiceImpl implements MatchingEligibilityService {
    private final AgeRangePolicy ageRangePolicy;

    @Override
    public EligibilityResult evaluate(UserProfile first, UserProfile second, LocalDate referenceDate) {
        if (referenceDate == null || first.getBirthDate() == null || second.getBirthDate() == null) {
            return EligibilityResult.rejected("BIRTH_DATE_REQUIRED", -1, -1, null, null);
        }
        int firstAge = ageAt(first.getBirthDate(), referenceDate);
        int secondAge = ageAt(second.getBirthDate(), referenceDate);
        AgeRange firstRange = ageRangePolicy.matchingRangeFor(firstAge);
        AgeRange secondRange = ageRangePolicy.matchingRangeFor(secondAge);

        if (firstAge < AgeRangePolicy.MINIMUM_AGE || secondAge < AgeRangePolicy.MINIMUM_AGE) {
            return EligibilityResult.rejected("UNDERAGE", firstAge, secondAge, firstRange, secondRange);
        }
        if (!isReady(first) || !isReady(second)) {
            return EligibilityResult.rejected("PROFILE_NOT_READY", firstAge, secondAge, firstRange, secondRange);
        }
        if (!firstRange.contains(secondAge) || !secondRange.contains(firstAge)) {
            return EligibilityResult.rejected("AGE_RANGE_NOT_MUTUAL", firstAge, secondAge, firstRange, secondRange);
        }
        if (!first.getPreferredGenders().contains(second.getGenderIdentity())
                || !second.getPreferredGenders().contains(first.getGenderIdentity())) {
            return EligibilityResult.rejected("GENDER_PREFERENCE_NOT_MUTUAL", firstAge, secondAge, firstRange, secondRange);
        }
        if ((first.isSameCityOnly() || second.isSameCityOnly()) && !sameCity(first, second)) {
            return EligibilityResult.rejected("CITY_PREFERENCE_NOT_MET", firstAge, secondAge, firstRange, secondRange);
        }
        return EligibilityResult.accepted(firstAge, secondAge, firstRange, secondRange);
    }

    private boolean isReady(UserProfile profile) {
        return profile.isProfileCompleted()
                && profile.isSensitiveDataConsent()
                && profile.isMatchingEnabled()
                && profile.getGenderIdentity() != null
                && profile.getSexualOrientation() != null
                && profile.getCity() != null
                && !profile.getCity().isBlank();
    }

    private boolean sameCity(UserProfile first, UserProfile second) {
        return normalize(first.getCity()).equals(normalize(second.getCity()))
                && normalize(first.getCountry()).equals(normalize(second.getCountry()));
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private int ageAt(java.time.LocalDate birthDate, LocalDate referenceDate) {
        return Period.between(birthDate, referenceDate).getYears();
    }
}
