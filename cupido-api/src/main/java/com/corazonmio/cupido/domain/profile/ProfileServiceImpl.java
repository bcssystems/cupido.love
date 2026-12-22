package com.corazonmio.cupido.domain.profile;

import java.time.LocalDate;
import java.time.Period;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corazonmio.cupido.domain.identityaccess.user.UserService;
import com.corazonmio.cupido.domain.audit.AuditService;
import com.corazonmio.cupido.domain.audit.enums.AuditAction;
import com.corazonmio.cupido.domain.profile.entity.UserProfile;
import com.corazonmio.cupido.domain.profile.exception.InvalidBirthDateException;
import com.corazonmio.cupido.domain.profile.exception.InvalidProfileException;
import com.corazonmio.cupido.domain.profile.exception.SensitiveDataConsentRequiredException;
import com.corazonmio.cupido.domain.profile.exception.UnderageUserException;
import com.corazonmio.cupido.domain.profile.exception.UserProfileNotFoundException;
import com.corazonmio.cupido.domain.profile.record.UpdateProfileCommand;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {
    private final ProfileRepository profileRepository;
    private final UserService userService;
    private final AuditService auditService;

    @Override
    @Transactional(readOnly = true)
    public UserProfile getByUserIdOrThrow(UUID userId) {
        return profileRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new UserProfileNotFoundException(userId));
    }

    @Override
    @Transactional
    public UserProfile update(UUID userId, UpdateProfileCommand command) {
        validate(command);

        UserProfile profile = profileRepository.findByUser_UserId(userId)
                .orElseGet(() -> new UserProfile(userService.getUserByIdOrThrow(userId)));

        profile.update(
                command.birthDate(),
                normalize(command.city()),
                normalize(command.country()),
                command.genderIdentity(),
                command.sexualOrientation(),
                normalizeInstagram(command.instagramUsername()),
                command.instagramVisible(),
                command.sameCityOnly(),
                command.matchingEnabled(),
                command.sensitiveDataConsent(),
                Set.copyOf(command.preferredGenders()));

        UserProfile saved = profileRepository.save(profile);
        auditService.record(userId, AuditAction.PROFILE_UPDATED, "USER_PROFILE", saved.getProfileId());
        return saved;
    }

    private void validate(UpdateProfileCommand command) {
        if (command.birthDate() == null || command.birthDate().isAfter(LocalDate.now())) {
            throw new InvalidBirthDateException(command.birthDate());
        }
        if (Period.between(command.birthDate(), LocalDate.now()).getYears() < 18) {
            throw new UnderageUserException();
        }
        if (isBlank(command.city()) || isBlank(command.country())
                || command.genderIdentity() == null || command.sexualOrientation() == null
                || command.preferredGenders() == null || command.preferredGenders().isEmpty()) {
            throw new InvalidProfileException("Complete profile information is required");
        }
        if (!command.sensitiveDataConsent()) {
            throw new SensitiveDataConsentRequiredException();
        }
        if (command.instagramVisible() && isBlank(command.instagramUsername())) {
            throw new InvalidProfileException("Instagram username is required when visibility is enabled");
        }
    }

    private String normalize(String value) {
        return value.trim();
    }

    private String normalizeInstagram(String value) {
        if (isBlank(value)) return null;
        String username = value.trim();
        if (username.startsWith("@")) username = username.substring(1);
        return username.toLowerCase(Locale.ROOT);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
