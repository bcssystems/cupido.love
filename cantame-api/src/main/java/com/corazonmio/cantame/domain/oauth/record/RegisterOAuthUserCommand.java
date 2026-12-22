package com.corazonmio.cantame.domain.oauth.record;

import com.corazonmio.cantame.domain.oauth.enums.OAuthProvider;

public record RegisterOAuthUserCommand(
    OAuthProvider provider,
    String subject,
    String email,
    String displayName,
    String timezone
) {}
