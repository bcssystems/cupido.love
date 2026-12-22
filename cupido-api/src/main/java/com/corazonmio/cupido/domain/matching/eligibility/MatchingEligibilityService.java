package com.corazonmio.cupido.domain.matching.eligibility;

import java.time.LocalDate;

import com.corazonmio.cupido.domain.matching.eligibility.record.EligibilityResult;
import com.corazonmio.cupido.domain.profile.entity.UserProfile;

public interface MatchingEligibilityService {
    EligibilityResult evaluate(UserProfile first, UserProfile second, LocalDate referenceDate);
}
