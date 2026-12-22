package com.corazonmio.cupido.domain.matching;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.corazonmio.cupido.domain.matching.entity.MatchingResult;
import com.corazonmio.cupido.domain.matching.enums.MatchingResultStatus;

public interface MatchingResultRepository extends JpaRepository<MatchingResult, UUID> {
    Optional<MatchingResult> findByCampaign_CampaignIdAndFirstUser_UserIdAndSecondUser_UserId(
            UUID campaignId, UUID firstUserId, UUID secondUserId);

    List<MatchingResult> findByCampaign_CampaignIdAndStatusOrderByFinalScoreDescCalculatedAtAsc(
            UUID campaignId, MatchingResultStatus status);
}
