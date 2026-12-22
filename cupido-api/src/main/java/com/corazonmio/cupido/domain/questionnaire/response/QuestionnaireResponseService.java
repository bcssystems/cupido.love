package com.corazonmio.cupido.domain.questionnaire.response;

import java.util.UUID;

import com.corazonmio.cupido.domain.questionnaire.response.dto.request.SubmitQuestionnaireRequest;
import com.corazonmio.cupido.domain.questionnaire.response.entity.QuestionnaireSubmission;

public interface QuestionnaireResponseService {
    QuestionnaireSubmission submitFromInvitation(String rawToken, SubmitQuestionnaireRequest request);
    QuestionnaireSubmission submitSelf(UUID userId, UUID campaignId, SubmitQuestionnaireRequest request);
}
