package com.corazonmio.cupido.domain.matching.interaction.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReportTwinRequest(@NotBlank @Size(max = 1000) String reason) {
}
