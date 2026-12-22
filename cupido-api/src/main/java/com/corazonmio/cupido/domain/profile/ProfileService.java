package com.corazonmio.cupido.domain.profile;

import java.util.UUID;

import com.corazonmio.cupido.domain.profile.entity.UserProfile;
import com.corazonmio.cupido.domain.profile.record.UpdateProfileCommand;

public interface ProfileService {
    UserProfile getByUserIdOrThrow(UUID userId);
    UserProfile update(UUID userId, UpdateProfileCommand command);
}
