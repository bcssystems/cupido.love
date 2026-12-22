package com.corazonmio.cupido.domain.questionnaire.response.dto.request;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public record SubmitQuestionnaireRequest(@NotEmpty List<@Valid AnswerRequest> answers) {
}
