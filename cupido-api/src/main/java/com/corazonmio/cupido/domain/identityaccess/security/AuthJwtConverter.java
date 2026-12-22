package com.corazonmio.cupido.domain.identityaccess.security;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.stereotype.Component;

import com.corazonmio.cupido.domain.identityaccess.auth.AuthSessionRepository;
import com.corazonmio.cupido.domain.identityaccess.auth.entity.AuthSession;
import com.corazonmio.cupido.domain.identityaccess.user.enums.UserStatus;
import com.corazonmio.cupido.domain.identityaccess.user.enums.UserRole;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AuthJwtConverter implements Converter<Jwt, UsernamePasswordAuthenticationToken> {
    private final AuthSessionRepository sessions;

    @Override
    public UsernamePasswordAuthenticationToken convert(Jwt jwt) {
        UUID userId = parseUuid(jwt.getSubject());
        UUID sessionId = parseUuid(jwt.getClaimAsString("sid"));

        AuthSession session = sessions.findByAuthSessionIdAndRevokedAtIsNull(sessionId)
                .orElseThrow(() -> new InvalidBearerTokenException("Session is not active"));

        if (!session.getUser().getUserId().equals(userId) || !session.getExpiresAt().isAfter(Instant.now())) {
            throw new InvalidBearerTokenException("Session does not match the token");
        }
        if (session.getUser().getStatus() != UserStatus.ACTIVE) {
            throw new InvalidBearerTokenException("User is disabled");
        }

        UserRole role = session.getUser().getRole();
        return UsernamePasswordAuthenticationToken.authenticated(
                new AuthContext(userId, sessionId), jwt,
                List.of(new SimpleGrantedAuthority("ROLE_" + role.name())));
    }

    private UUID parseUuid(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new InvalidBearerTokenException("Malformed token claims");
        }
    }
}
