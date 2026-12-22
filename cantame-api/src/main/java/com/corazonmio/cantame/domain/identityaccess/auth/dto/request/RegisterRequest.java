package com.corazonmio.cantame.domain.identityaccess.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(max = 64) String timezone,
        @Size(max = 100) String displayName) {
}
