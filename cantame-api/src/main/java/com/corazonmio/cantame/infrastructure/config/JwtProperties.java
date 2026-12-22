package com.corazonmio.cantame.infrastructure.config;

import java.time.Duration;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@ConfigurationProperties(prefix = "app.security.jwt")
@Validated
public record JwtProperties(
    @Valid @NotNull TokenConfig access, 
    @Valid @NotNull TokenConfig refresh,
    @Valid @NotNull TokenConfig signup) {
    public record TokenConfig(
        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9+/]{43}=$",
                message = "debe ser base64 de 32 bytes (openssl rand -base64 32)")
        String secret,
        @NotNull Duration expiration) {}

    @Validated
    @ConfigurationProperties(prefix = "app.cors")
    public record CorsProperties(
        @NotEmpty List<@NotBlank String> allowedOrigins
    ) {}
}
