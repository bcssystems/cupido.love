package com.corazonmio.cupido.domain.matching;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.corazonmio.cupido.domain.matching.entity.MatchingResult;

public interface MatchingResultRepository extends JpaRepository<MatchingResult, UUID> {
    Optional<MatchingResult> findByCampaign_CampaignIdAndFirstUser_UserIdAndSecondUser_UserId(
            UUID campaignId, UUID firstUserId, UUID secondUserId);
}
