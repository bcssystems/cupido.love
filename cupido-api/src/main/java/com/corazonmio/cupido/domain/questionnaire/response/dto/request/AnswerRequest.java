package com.corazonmio.cupido.domain.questionnaire.response.dto.request;

import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.validation.constraints.NotNull;

public record AnswerRequest(@NotNull UUID questionId, @NotNull JsonNode value) {
}
