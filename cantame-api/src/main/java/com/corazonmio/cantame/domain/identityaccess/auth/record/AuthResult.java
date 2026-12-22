package com.corazonmio.cantame.domain.identityaccess.auth.record;

import com.corazonmio.cantame.domain.identityaccess.user.entity.User;

public record AuthResult(User user, AuthTokens tokens) {
    
}
