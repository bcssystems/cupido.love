package com.corazonmio.cupido.domain.notification.entity;

import java.time.Instant;
import java.util.UUID;

import com.corazonmio.cupido.domain.identityaccess.user.entity.User;
import com.corazonmio.cupido.domain.notification.enums.NotificationType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cupido_notifications")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CupidoNotification {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "notification_id", nullable = false, updatable = false)
    private UUID notificationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "notification_type", nullable = false, updatable = false)
    private NotificationType type;

    @Column(nullable = false, length = 150, updatable = false)
    private String title;

    @Column(nullable = false, length = 1000, updatable = false)
    private String body;

    @Column(name = "campaign_id", updatable = false)
    private UUID campaignId;

    @Column(name = "match_id", updatable = false)
    private UUID matchId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "read_at")
    private Instant readAt;

    public CupidoNotification(User user, NotificationType type, String title, String body,
            UUID campaignId, UUID matchId) {
        this.user = user;
        this.type = type;
        this.title = title;
        this.body = body;
        this.campaignId = campaignId;
        this.matchId = matchId;
    }

    public void markRead(Instant now) {
        if (readAt == null) readAt = now;
    }
}
