package com.corazonmio.cupido.domain.questionnaire.dto.response;

import java.util.List;
import java.util.UUID;

import com.corazonmio.cupido.domain.questionnaire.entity.Question;
import com.corazonmio.cupido.domain.questionnaire.enums.QuestionCategory;
import com.corazonmio.cupido.domain.questionnaire.enums.QuestionType;

public record QuestionResponse(
        UUID questionId,
        String code,
        String prompt,
        QuestionType type,
        QuestionCategory category,
        boolean required,
        List<QuestionOptionResponse> options) {

    public static QuestionResponse from(Question question, boolean required) {
        return new QuestionResponse(
                question.getQuestionId(),
                question.getCode(),
                question.getPrompt(),
                question.getType(),
                question.getCategory(),
                required,
                question.getOptions().stream().map(QuestionOptionResponse::from).toList());
    }
}
