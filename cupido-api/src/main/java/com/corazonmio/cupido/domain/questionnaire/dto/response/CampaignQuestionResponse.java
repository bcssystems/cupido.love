package com.corazonmio.cupido.domain.questionnaire.dto.response;

import java.util.List;
import java.util.UUID;

import com.corazonmio.cupido.domain.questionnaire.entity.CampaignQuestion;
import com.corazonmio.cupido.domain.questionnaire.enums.QuestionCategory;
import com.corazonmio.cupido.domain.questionnaire.enums.QuestionType;

public record CampaignQuestionResponse(
        UUID questionId,
        String code,
        String prompt,
        QuestionType type,
        QuestionCategory category,
        boolean required,
        int displayOrder,
        List<QuestionOptionResponse> options) {
    public static CampaignQuestionResponse from(CampaignQuestion item) {
        var question = item.getQuestion();
        return new CampaignQuestionResponse(question.getQuestionId(), question.getCode(), question.getPrompt(),
                question.getType(), question.getCategory(), item.isRequired(), item.getDisplayOrder(),
                question.getOptions().stream().map(QuestionOptionResponse::from).toList());
    }
}
