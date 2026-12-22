package com.corazonmio.cantame.domain.identityaccess.token;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

import com.corazonmio.cantame.domain.identityaccess.oauth.enums.OAuthProvider;
import com.corazonmio.cantame.domain.identityaccess.token.exception.InvalidTokenException;
import com.corazonmio.cantame.infrastructure.config.JwtProperties;
import com.nimbusds.jose.jwk.source.ImmutableSecret;

@Service
public class TokenServiceImpl implements TokenService {
    private final Signer access;
    private final Signer refresh;
    private final Signer signup;

    public TokenServiceImpl(JwtProperties props) {
        this.access = new Signer(props.access());
        this.refresh = new Signer(props.refresh());
        this.signup = new Signer(props.signup());
    }

    public JwtDecoder accessDecoder() {
        return access.decoder;
    }

    public String generateAccessToken(UUID userId, UUID sessionId) {
        return access.sign(JwtClaimsSet.builder()
                .subject(userId.toString())
                .claim("sid", sessionId.toString()), UUID.randomUUID());
    }

    public String generateRefreshToken(UUID userId, UUID sessionId, UUID jti) {
        return refresh.sign(JwtClaimsSet.builder()
                .subject(userId.toString())
                .claim("sid", sessionId.toString()), jti);
    }

    public String generateSignupToken(OAuthProvider provider, String subject, String email, String name) {
        return signup.sign(JwtClaimsSet.builder()
                .subject(subject)
                .claim("provider", provider.name())
                .claim("email", email)
                .claim("name", name), UUID.randomUUID());
    }

    public Jwt verifyRefreshToken(String token) {
        return refresh.verify(token);
    }

    public Jwt verifySignupToken(String token) {
        return signup.verify(token);
    }

    public String hashToken(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }

    private static final class Signer {
        private final Duration ttl;
        private final JwtEncoder encoder;
        private final NimbusJwtDecoder decoder;

        Signer(JwtProperties.TokenConfig config) {
            byte[] keyBytes = Base64.getDecoder().decode(config.secret());
            if (keyBytes.length < 32) {
                throw new IllegalStateException("JWT secret must be at least 32 bytes (256 bits)");
            }
            SecretKey key = new SecretKeySpec(keyBytes, "HmacSHA256");
            this.ttl = config.expiration();
            this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
            this.decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        }

        String sign(JwtClaimsSet.Builder claims, UUID jti) {
            Instant now = Instant.now();
            JwtClaimsSet set = claims.id(jti.toString()).issuedAt(now).expiresAt(now.plus(ttl)).build();
            JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
            return encoder.encode(JwtEncoderParameters.from(header, set)).getTokenValue();
        }

        Jwt verify(String token) {
            if (token == null || token.isBlank()) throw new InvalidTokenException();
            try {
                return decoder.decode(token);
            } catch (JwtException ex) {
                throw new InvalidTokenException();
            }
        }
    }
}
