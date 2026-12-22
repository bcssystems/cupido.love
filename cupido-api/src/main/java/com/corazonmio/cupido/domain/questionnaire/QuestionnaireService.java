package com.corazonmio.cupido.domain.questionnaire;

import java.util.List;
import java.util.UUID;

import com.corazonmio.cupido.domain.questionnaire.dto.request.AssignQuestionRequest;
import com.corazonmio.cupido.domain.questionnaire.dto.request.CreateQuestionRequest;
import com.corazonmio.cupido.domain.questionnaire.dto.response.QuestionResponse;

public interface QuestionnaireService {
    QuestionResponse create(CreateQuestionRequest request);
    void assignToCampaign(UUID campaignId, UUID questionId, AssignQuestionRequest request);
    List<QuestionResponse> getPublicQuestions(String campaignSlug);
}
