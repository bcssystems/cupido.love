package com.corazonmio.cupido.domain.questionnaire.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record QuestionOptionRequest(
        @NotBlank @Size(max = 50) String key,
        @NotBlank @Size(max = 200) String label,
        @Positive int sortOrder) {
}
