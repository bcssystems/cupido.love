package com.corazonmio.cupido.domain.matching.interaction.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record RateTwinRequest(@Min(1) @Max(5) short rating) {
}
