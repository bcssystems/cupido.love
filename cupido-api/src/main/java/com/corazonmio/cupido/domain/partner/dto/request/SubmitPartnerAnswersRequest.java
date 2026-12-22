package com.corazonmio.cupido.domain.partner.dto.request;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record SubmitPartnerAnswersRequest(
        @NotNull UUID subjectUserId,
        @NotEmpty List<@Valid PartnerAnswerRequest> answers) {
}
