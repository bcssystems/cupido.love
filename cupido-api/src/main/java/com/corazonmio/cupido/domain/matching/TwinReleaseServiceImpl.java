package com.corazonmio.cupido.domain.matching;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corazonmio.cupido.domain.event.campaign.CampaignRepository;
import com.corazonmio.cupido.domain.event.campaign.enums.CampaignStatus;
import com.corazonmio.cupido.domain.event.campaign.exception.CampaignNotFoundException;
import com.corazonmio.cupido.domain.matching.entity.MatchingResult;
import com.corazonmio.cupido.domain.matching.enums.MatchingResultStatus;
import com.corazonmio.cupido.domain.notification.NotificationService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TwinReleaseServiceImpl implements TwinReleaseService {
    private final CampaignRepository campaignRepository;
    private final MatchingResultRepository matchingResultRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public int releaseDueCampaign(UUID campaignId, Instant now) {
        var campaign = campaignRepository.findByIdForUpdate(campaignId)
                .orElseThrow(() -> new CampaignNotFoundException(campaignId));
        if (campaign.getStatus() != CampaignStatus.MATCHING
                || !isDue(campaign.getTwinsReleaseAt(), campaign.getTimezone(), now)) {
            return 0;
        }

        Set<UUID> assignedUsers = new HashSet<>();
        int released = 0;
        for (MatchingResult result : matchingResultRepository
                .findByCampaign_CampaignIdAndStatusOrderByFinalScoreDescCalculatedAtAsc(
                        campaignId, MatchingResultStatus.CALCULATED)) {
            UUID firstUserId = result.getFirstUser().getUserId();
            UUID secondUserId = result.getSecondUser().getUserId();
            if (assignedUsers.contains(firstUserId) || assignedUsers.contains(secondUserId)) continue;
            result.release(now);
            notificationService.notifyTwinReleased(result);
            assignedUsers.add(firstUserId);
            assignedUsers.add(secondUserId);
            released++;
        }
        campaign.transitionTo(CampaignStatus.RELEASED);
        notificationService.notifyCampaignChanged(campaign, "La campaña ha sido liberada.");
        return released;
    }

    @Override
    @Transactional
    public int releaseDueCampaigns(Instant now) {
        int released = 0;
        for (var campaign : campaignRepository
                .findByStatusAndTwinsReleaseAtLessThanEqual(CampaignStatus.MATCHING, now)) {
            released += releaseDueCampaign(campaign.getCampaignId(), now);
        }
        return released;
    }

    private boolean isDue(Instant releaseAt, String timezone, Instant now) {
        ZoneId zone = ZoneId.of(timezone);
        ZonedDateTime campaignNow = now.atZone(zone);
        ZonedDateTime releaseDateTime = releaseAt.atZone(zone);
        return !campaignNow.isBefore(releaseDateTime);
    }
}
