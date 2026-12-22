package com.corazonmio.cupido.domain.matching;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.corazonmio.cupido.domain.matching.entity.MatchingResult;
import com.corazonmio.cupido.domain.matching.enums.MatchingResultStatus;

public interface MatchingResultRepository extends JpaRepository<MatchingResult, UUID> {
    interface MatchingPairIds {
        UUID getFirstUserId();
        UUID getSecondUserId();
    }

    Optional<MatchingResult> findByCampaign_CampaignIdAndFirstUser_UserIdAndSecondUser_UserId(
            UUID campaignId, UUID firstUserId, UUID secondUserId);

    @Query("select m.firstUser.userId as firstUserId, m.secondUser.userId as secondUserId "
            + "from MatchingResult m where m.campaign.campaignId = :campaignId")
    List<MatchingPairIds> findPairIdsByCampaignId(@Param("campaignId") UUID campaignId);

    List<MatchingResult> findByCampaign_CampaignIdAndStatusOrderByFinalScoreDescCalculatedAtAsc(
            UUID campaignId, MatchingResultStatus status);

    @Query("select m from MatchingResult m where m.campaign.campaignId = :campaignId "
            + "and m.status = :status and (m.firstUser.userId = :userId or m.secondUser.userId = :userId) "
            + "order by m.finalScore desc, m.releasedAt asc")
    List<MatchingResult> findReleasedForUser(@Param("campaignId") UUID campaignId,
            @Param("userId") UUID userId, @Param("status") MatchingResultStatus status);

    Optional<MatchingResult> findByMatchIdAndStatus(UUID matchId, MatchingResultStatus status);
}
