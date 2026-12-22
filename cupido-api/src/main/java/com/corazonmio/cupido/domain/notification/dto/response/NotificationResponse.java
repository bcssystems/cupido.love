package com.corazonmio.cupido.domain.notification.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.corazonmio.cupido.domain.notification.entity.CupidoNotification;
import com.corazonmio.cupido.domain.notification.enums.NotificationType;

public record NotificationResponse(
        UUID notificationId,
        NotificationType type,
        String title,
        String body,
        UUID campaignId,
        UUID matchId,
        Instant createdAt,
        Instant readAt) {

    public static NotificationResponse from(CupidoNotification notification) {
        return new NotificationResponse(
                notification.getNotificationId(),
                notification.getType(),
                notification.getTitle(),
                notification.getBody(),
                notification.getCampaignId(),
                notification.getMatchId(),
                notification.getCreatedAt(),
                notification.getReadAt());
    }
}
