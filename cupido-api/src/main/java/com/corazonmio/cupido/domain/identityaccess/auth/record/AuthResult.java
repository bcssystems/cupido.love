package com.corazonmio.cupido.domain.identityaccess.auth.record;

import com.corazonmio.cupido.domain.identityaccess.user.entity.User;

public record AuthResult(User user, AuthTokens tokens) {
    
}
