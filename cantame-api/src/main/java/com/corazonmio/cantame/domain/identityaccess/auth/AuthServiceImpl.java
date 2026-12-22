package com.corazonmio.cantame.domain.identityaccess.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.UUID;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corazonmio.cantame.domain.identityaccess.auth.entity.AuthSession;
import com.corazonmio.cantame.domain.identityaccess.auth.exception.AccountDisabledException;
import com.corazonmio.cantame.domain.identityaccess.auth.record.AuthResult;
import com.corazonmio.cantame.domain.identityaccess.auth.record.AuthTokens;
import com.corazonmio.cantame.domain.identityaccess.auth.record.RegisterCommand;
import com.corazonmio.cantame.domain.identityaccess.oauth.OAuthService;
import com.corazonmio.cantame.domain.identityaccess.oauth.enums.OAuthProvider;
import com.corazonmio.cantame.domain.identityaccess.oauth.record.RegisterOAuthUserCommand;
import com.corazonmio.cantame.domain.identityaccess.token.TokenService;
import com.corazonmio.cantame.domain.identityaccess.token.exception.InvalidTokenException;
import com.corazonmio.cantame.domain.identityaccess.user.UserService;
import com.corazonmio.cantame.domain.identityaccess.user.entity.User;
import com.corazonmio.cantame.domain.identityaccess.user.enums.UserStatus;
import com.corazonmio.cantame.infrastructure.config.JwtProperties;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final AuthSessionRepository sessionRepository;
    private final UserService userService;
    private final TokenService tokenService;
    private final JwtProperties jwt;
    private final OAuthService oAuthService;

    @Override
    @Transactional
    public AuthTokens startSession(UUID userId) {
        User user = userService.getUserByIdOrThrow(userId);
        if (user.getStatus() != UserStatus.ACTIVE) throw new AccountDisabledException();

        Instant now = Instant.now();
        sessionRepository.findByUser_UserIdAndRevokedAtIsNull(userId)
            .ifPresent(old -> sessionRepository.revoke(old.getAuthSessionId(), now));

        UUID sessionId = UUID.randomUUID();
        UUID jti = UUID.randomUUID();
        String refreshToken = tokenService.generateRefreshToken(userId, sessionId, jti);

        sessionRepository.saveAndFlush(new AuthSession(
                sessionId, user, tokenService.hashToken(refreshToken), jti,
                now.plus(jwt.refresh().expiration())));

        return new AuthTokens(tokenService.generateAccessToken(userId, sessionId), refreshToken);
    }

    @Override
    @Transactional
    public AuthResult register(RegisterCommand command) {
        Jwt signup = tokenService.verifySignupToken(command.signupToken());

        String email = signup.getClaimAsString("email");
        String providerName = signup.getClaimAsString("provider");
        if (email == null || email.isBlank() || signup.getSubject() == null || providerName == null) {
            throw new InvalidTokenException();
        }

        OAuthProvider provider;
        try {
            provider = OAuthProvider.valueOf(providerName);
        } catch (IllegalArgumentException ex) {
            throw new InvalidTokenException();
        }

        User user = oAuthService.registerUser(new RegisterOAuthUserCommand(
                provider, signup.getSubject(), email,
                resolveDisplayName(command.displayName(), signup.getClaimAsString("name"), email),
                command.timezone()));

        return new AuthResult(user, startSession(user.getUserId()));
    }

    // noRollbackFor: al detectar reutilización se REVOCA la sesión y después se lanza la excepción;
    // sin esto el rollback desharía la revocación y el ataque quedaría sin castigo.
    @Override
    @Transactional(noRollbackFor = InvalidTokenException.class)
    public AuthTokens refresh(String refreshToken) {
        Jwt jwtToken = tokenService.verifyRefreshToken(refreshToken);
        UUID sessionId = parseUuid(jwtToken.getClaimAsString("sid"));
        UUID userId = parseUuid(jwtToken.getSubject());
        Instant now = Instant.now();

        AuthSession session = sessionRepository.findByAuthSessionIdAndRevokedAtIsNull(sessionId)
                .orElseThrow(InvalidTokenException::new);

        String presentedHash = tokenService.hashToken(refreshToken);
        boolean reused = !MessageDigest.isEqual(
                session.getRefreshHash().getBytes(StandardCharsets.UTF_8),
                presentedHash.getBytes(StandardCharsets.UTF_8));

        if (reused
                || !session.getUser().getUserId().equals(userId)
                || !session.getExpiresAt().isAfter(now)
                || session.getUser().getStatus() != UserStatus.ACTIVE) {
            sessionRepository.revoke(sessionId, now);
            throw new InvalidTokenException();
        }

        UUID newJti = UUID.randomUUID();
        String newRefreshToken = tokenService.generateRefreshToken(userId, sessionId, newJti);

        // UPDATE condicional: solo gana una petición si dos llegan a la vez con el mismo refresh.
        int rotated = sessionRepository.rotate(sessionId, presentedHash,
                tokenService.hashToken(newRefreshToken), newJti,
                now.plus(jwt.refresh().expiration()), now);
        if (rotated == 0) {
            sessionRepository.revoke(sessionId, now);
            throw new InvalidTokenException();
        }

        return new AuthTokens(tokenService.generateAccessToken(userId, sessionId), newRefreshToken);
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        try {
            Jwt jwtToken = tokenService.verifyRefreshToken(refreshToken);
            sessionRepository.revoke(parseUuid(jwtToken.getClaimAsString("sid")), Instant.now());
        } catch (InvalidTokenException ex) {
            //Due or invalid token: there is not session to close, the logout is already successful.
        }
    }

    private String resolveDisplayName(String requested, String fromProvider, String email) {
        if (requested != null && !requested.isBlank()) return requested.trim();
        if (fromProvider != null && !fromProvider.isBlank()) return fromProvider.trim();
        return email.substring(0, email.indexOf('@') > 0 ? email.indexOf('@') : email.length());
    }

    private UUID parseUuid(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new InvalidTokenException();
        }
    }
}
