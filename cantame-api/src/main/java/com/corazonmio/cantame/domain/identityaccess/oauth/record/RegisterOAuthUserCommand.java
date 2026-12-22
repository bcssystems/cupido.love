package com.corazonmio.cantame.domain.identityaccess.oauth.record;

import com.corazonmio.cantame.domain.identityaccess.oauth.enums.OAuthProvider;

public record RegisterOAuthUserCommand(
    OAuthProvider provider,
    String subject,
    String email,
    String displayName,
    String timezone
) {}
