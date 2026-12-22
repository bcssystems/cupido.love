package com.corazonmio.cantame.domain.identityaccess.auth;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corazonmio.cantame.domain.identityaccess.auth.entity.AuthSession;
import com.corazonmio.cantame.domain.identityaccess.auth.exception.AccountDisabledException;
import com.corazonmio.cantame.domain.identityaccess.auth.record.AuthTokens;
import com.corazonmio.cantame.domain.identityaccess.token.TokenService;
import com.corazonmio.cantame.domain.identityaccess.user.UserService;
import com.corazonmio.cantame.domain.identityaccess.user.entity.User;
import com.corazonmio.cantame.domain.identityaccess.user.enums.UserStatus;
import com.corazonmio.cantame.infrastructure.config.JwtProperties;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final AuthSessionRepository sessionRespository;
    private final UserService userService;
    private final TokenService tokenService;
    private final JwtProperties jwt;

    @Override
    @Transactional
    public AuthTokens startSession(UUID userId) {
        User user = userService.getUserByIdOrThrow(userId);
        if (user.getStatus() != UserStatus.ACTIVE) throw new AccountDisabledException();

        Instant now = Instant.now();
        sessionRespository.findByUserIdAndRevokedAtIsNull(userId)
            .ifPresent(old -> sessionRespository.revoke(old.getId(), now));

        UUID sessionId = UUID.randomUUID();
        UUID jti = UUID.randomUUID();
        String refreshToken = tokenService.generateRefreshToken(userId, sessionId, jti);

        sessionRespository.saveAndFlush(new AuthSession(
                sessionId, user, tokenService.hashToken(refreshToken), jti,
                now.plus(jwt.refresh().expiration())));

        return new AuthTokens(tokenService.generateAccessToken(userId, sessionId), refreshToken);
    }
}
