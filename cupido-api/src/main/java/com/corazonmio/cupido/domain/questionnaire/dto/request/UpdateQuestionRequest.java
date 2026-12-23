package com.corazonmio.cupido.domain.questionnaire.dto.request;

import java.util.List;

import com.corazonmio.cupido.domain.questionnaire.enums.QuestionCategory;
import com.corazonmio.cupido.domain.questionnaire.enums.QuestionType;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateQuestionRequest(
        @NotBlank @Size(max = 500) String prompt,
        @NotNull QuestionType type,
        @NotNull QuestionCategory category,
        @Valid List<QuestionOptionRequest> options) {
}
