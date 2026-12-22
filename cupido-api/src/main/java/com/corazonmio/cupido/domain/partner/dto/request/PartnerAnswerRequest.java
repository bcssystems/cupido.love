package com.corazonmio.cupido.domain.partner.dto.request;

import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.validation.constraints.NotNull;

public record PartnerAnswerRequest(@NotNull UUID questionId, @NotNull JsonNode value) {
}
