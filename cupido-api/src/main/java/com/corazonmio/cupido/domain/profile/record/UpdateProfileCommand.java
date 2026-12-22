package com.corazonmio.cupido.domain.profile.record;

import java.time.LocalDate;
import java.util.Set;

import com.corazonmio.cupido.domain.profile.enums.GenderIdentity;
import com.corazonmio.cupido.domain.profile.enums.SexualOrientation;

public record UpdateProfileCommand(
        LocalDate birthDate,
        String city,
        String country,
        GenderIdentity genderIdentity,
        SexualOrientation sexualOrientation,
        Set<GenderIdentity> preferredGenders,
        boolean sameCityOnly,
        String instagramUsername,
        boolean instagramVisible,
        boolean matchingEnabled,
        boolean sensitiveDataConsent) {
}
