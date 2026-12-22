package com.corazonmio.cupido.domain.questionnaire.response;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.corazonmio.cupido.domain.questionnaire.response.entity.QuestionnaireSubmission;
import com.corazonmio.cupido.domain.questionnaire.response.enums.ResponseSource;

public interface QuestionnaireSubmissionRepository extends JpaRepository<QuestionnaireSubmission, UUID> {
    boolean existsByTargetUser_UserIdAndCampaign_CampaignIdAndSource(
            UUID targetUserId, UUID campaignId, ResponseSource source);
}
