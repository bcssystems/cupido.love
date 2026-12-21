package com.corazonmio.cantame.domain.user.record;

import com.corazonmio.cantame.domain.user.enums.OAuthProvider;

public record CreateUserCommand(
    OAuthProvider provider,
    String subject,
    String email,
    String displayName,
    String timezone
) {}
