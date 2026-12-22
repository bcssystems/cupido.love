package com.corazonmio.cupido.domain.identityaccess.user.dto.response;

import java.util.UUID;
import com.corazonmio.cupido.domain.identityaccess.user.entity.User;

public record UserResponse(UUID id, String email, String displayName, String timezone) {
    public static UserResponse from(User user) {
        return new UserResponse(
            user.getUserId(), 
            user.getEmail(), 
            user.getDisplayName(), 
            user.getTimezone());
    }
}
