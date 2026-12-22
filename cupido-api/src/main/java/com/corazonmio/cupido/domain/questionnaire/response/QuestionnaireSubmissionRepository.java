package com.corazonmio.cupido.domain.questionnaire.response;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import com.corazonmio.cupido.domain.questionnaire.response.entity.QuestionnaireSubmission;
import com.corazonmio.cupido.domain.questionnaire.response.enums.ResponseSource;
import com.corazonmio.cupido.domain.questionnaire.response.enums.ResponseStatus;

import java.util.List;
import java.util.Optional;

public interface QuestionnaireSubmissionRepository extends JpaRepository<QuestionnaireSubmission, UUID> {
    boolean existsByTargetUser_UserIdAndCampaign_CampaignIdAndSource(
            UUID targetUserId, UUID campaignId, ResponseSource source);

    @EntityGraph(attributePaths = { "answers", "answers.question" })
    Optional<QuestionnaireSubmission> findByTargetUser_UserIdAndCampaign_CampaignIdAndSourceAndStatus(
            UUID targetUserId, UUID campaignId, ResponseSource source, ResponseStatus status);

    @EntityGraph(attributePaths = { "answers", "answers.question" })
    List<QuestionnaireSubmission> findByCampaign_CampaignIdAndSourceAndStatusOrderBySubmittedAtAsc(
            UUID campaignId, ResponseSource source, ResponseStatus status);
}
