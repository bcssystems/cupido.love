package com.corazonmio.cantame.domain.identityaccess.token;

import java.util.UUID;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import com.corazonmio.cantame.domain.identityaccess.oauth.enums.OAuthProvider;

public interface TokenService {
    JwtDecoder accessDecoder();
    String generateAccessToken(UUID userId, UUID sessionId);
    String generateRefreshToken(UUID userId, UUID sessionId, UUID jti);
    String generateSignupToken(OAuthProvider provider, String subject, String email, String displayName);
    Jwt verifyRefreshToken(String token);
    Jwt verifySignupToken(String token);
    String hashToken(String token);

}
