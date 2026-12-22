package com.corazonmio.cupido.domain.profile.dto.request;

import java.time.LocalDate;
import java.util.Set;

import com.corazonmio.cupido.domain.profile.enums.GenderIdentity;
import com.corazonmio.cupido.domain.profile.enums.SexualOrientation;
import com.corazonmio.cupido.domain.profile.record.UpdateProfileCommand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotNull @PastOrPresent LocalDate birthDate,
        @NotBlank @Size(max = 100) String city,
        @NotBlank @Size(max = 100) String country,
        @NotNull GenderIdentity genderIdentity,
        @NotNull SexualOrientation sexualOrientation,
        @NotEmpty Set<GenderIdentity> preferredGenders,
        boolean sameCityOnly,
        @Size(max = 100) String instagramUsername,
        boolean instagramVisible,
        boolean matchingEnabled,
        boolean sensitiveDataConsent) {

    public UpdateProfileCommand toCommand() {
        return new UpdateProfileCommand(
                birthDate, city, country, genderIdentity, sexualOrientation,
                preferredGenders, sameCityOnly, instagramUsername, instagramVisible,
                matchingEnabled, sensitiveDataConsent);
    }
}
