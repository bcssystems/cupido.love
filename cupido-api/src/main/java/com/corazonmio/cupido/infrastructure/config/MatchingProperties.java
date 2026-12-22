package com.corazonmio.cupido.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "app.matching")
public record MatchingProperties(
        @DefaultValue("100") int maxCandidatesPerUser) {
    public MatchingProperties {
        if (maxCandidatesPerUser < 1 || maxCandidatesPerUser > 1000) {
            throw new IllegalArgumentException("maxCandidatesPerUser must be between 1 and 1000");
        }
    }
}
