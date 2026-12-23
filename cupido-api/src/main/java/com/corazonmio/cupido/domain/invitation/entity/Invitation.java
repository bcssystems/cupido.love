package com.corazonmio.cupido.domain.invitation.entity;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.corazonmio.cupido.domain.event.campaign.entity.Campaign;
import com.corazonmio.cupido.domain.identityaccess.user.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "invitations", uniqueConstraints = @UniqueConstraint(
        name = "uq_invitations_token_hash", columnNames = "token_hash"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Invitation {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "invitation_id", nullable = false, updatable = false)
    private UUID invitationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_user_id", nullable = false, updatable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "campaign_id", nullable = false, updatable = false)
    private Campaign campaign;

    @Column(name = "token_hash", nullable = false, unique = true, updatable = false)
    private String tokenHash;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "max_responses", nullable = false)
    private int maxResponses;

    @Column(name = "response_count", nullable = false)
    private int responseCount;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Invitation(User owner, Campaign campaign, String tokenHash, Instant expiresAt, int maxResponses) {
        this.owner = owner;
        this.campaign = campaign;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
        this.maxResponses = maxResponses;
    }

    public void revoke(Instant now) {
        this.revokedAt = now;
    }

    public void replaceTokenHash(String tokenHash) {
        this.tokenHash = tokenHash;
    }

    public boolean isAvailable(Instant now) {
        return revokedAt == null && expiresAt.isAfter(now) && responseCount < maxResponses;
    }
}
