package com.corazonmio.cupido.domain.questionnaire.dto.response;

import java.util.UUID;

import com.corazonmio.cupido.domain.questionnaire.entity.QuestionOption;

public record QuestionOptionResponse(UUID optionId, String key, String label, int sortOrder) {
    public static QuestionOptionResponse from(QuestionOption option) {
        return new QuestionOptionResponse(option.getOptionId(), option.getKey(), option.getLabel(), option.getSortOrder());
    }
}
