package com.corazonmio.cupido.domain.identityaccess.auth;

import java.util.UUID;

import com.corazonmio.cupido.domain.identityaccess.auth.record.AuthResult;
import com.corazonmio.cupido.domain.identityaccess.auth.record.AuthTokens;
import com.corazonmio.cupido.domain.identityaccess.auth.record.RegisterCommand;

public interface AuthService {
    AuthTokens startSession(UUID userId);
    AuthResult register(RegisterCommand command);
    AuthTokens refresh(String refreshToken);
    void logout(String refreshToken);
}
