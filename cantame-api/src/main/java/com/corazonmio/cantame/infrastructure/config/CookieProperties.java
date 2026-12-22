package com.corazonmio.cantame.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;

@Validated
@ConfigurationProperties(prefix = "app.security.cookies")
public record CookieProperties(
        @DefaultValue("true") boolean secure,
        @DefaultValue("Strict") @NotBlank String sameSite) {
}
