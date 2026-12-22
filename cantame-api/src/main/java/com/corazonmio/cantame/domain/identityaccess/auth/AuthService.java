package com.corazonmio.cantame.domain.identityaccess.auth;

import java.util.UUID;

import com.corazonmio.cantame.domain.identityaccess.auth.record.AuthTokens;

public interface AuthService {
    AuthTokens startSession(UUID userId);
}
