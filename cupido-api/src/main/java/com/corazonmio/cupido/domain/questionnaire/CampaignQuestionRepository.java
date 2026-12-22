package com.corazonmio.cupido.domain.questionnaire;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.corazonmio.cupido.domain.questionnaire.entity.CampaignQuestion;

public interface CampaignQuestionRepository extends JpaRepository<CampaignQuestion, UUID> {
    boolean existsByCampaign_CampaignIdAndQuestion_QuestionId(UUID campaignId, UUID questionId);
    boolean existsByCampaign_CampaignIdAndDisplayOrder(UUID campaignId, int displayOrder);
    List<CampaignQuestion> findByCampaign_CampaignIdOrderByDisplayOrderAsc(UUID campaignId);
}
