package com.corazonmio.cupido.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.google.places")
public record GooglePlacesProperties(String apiKey, String baseUrl) {
}
