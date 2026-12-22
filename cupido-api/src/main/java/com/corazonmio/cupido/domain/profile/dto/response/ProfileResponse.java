package com.corazonmio.cupido.domain.profile.dto.response;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import com.corazonmio.cupido.domain.profile.entity.UserProfile;
import com.corazonmio.cupido.domain.profile.enums.GenderIdentity;
import com.corazonmio.cupido.domain.profile.enums.SexualOrientation;

public record ProfileResponse(
        UUID profileId,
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
        boolean profileCompleted,
        boolean sensitiveDataConsent) {

    public static ProfileResponse from(UserProfile profile) {
        return new ProfileResponse(
                profile.getProfileId(),
                profile.getBirthDate(),
                profile.getCity(),
                profile.getCountry(),
                profile.getGenderIdentity(),
                profile.getSexualOrientation(),
                Set.copyOf(profile.getPreferredGenders()),
                profile.isSameCityOnly(),
                profile.getInstagramUsername(),
                profile.isInstagramVisible(),
                profile.isMatchingEnabled(),
                profile.isProfileCompleted(),
                profile.isSensitiveDataConsent());
    }
}
