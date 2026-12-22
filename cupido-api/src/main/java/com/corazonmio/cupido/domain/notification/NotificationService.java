package com.corazonmio.cupido.domain.notification;

import java.util.List;
import java.util.UUID;

import com.corazonmio.cupido.domain.event.campaign.entity.Campaign;
import com.corazonmio.cupido.domain.matching.entity.MatchingResult;
import com.corazonmio.cupido.domain.notification.dto.response.NotificationResponse;

public interface NotificationService {
    List<NotificationResponse> listForUser(UUID userId);
    void markRead(UUID userId, UUID notificationId);
    void notifyTwinReleased(MatchingResult match);
    void notifyMatchRated(MatchingResult match, UUID raterId, short rating);
    void notifyCampaignChanged(Campaign campaign, String changeDescription);
}
