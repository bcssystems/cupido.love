package com.corazonmio.cupido.domain.questionnaire.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AssignQuestionRequest(
        @NotNull @Positive Integer displayOrder,
        boolean required) {
}
