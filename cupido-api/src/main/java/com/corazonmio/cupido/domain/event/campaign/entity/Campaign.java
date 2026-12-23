package com.corazonmio.cupido.domain.event.campaign.entity;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.corazonmio.cupido.domain.event.campaign.enums.CampaignStatus;
import com.corazonmio.cupido.domain.event.campaign.exception.InvalidCampaignTransitionException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "campaigns")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Campaign {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "campaign_id", nullable = false, updatable = false)
    private UUID campaignId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true, updatable = false)
    private String slug;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "registration_ends_at", nullable = false)
    private Instant registrationEndsAt;

    @Column(name = "matching_closes_at", nullable = false)
    private Instant matchingClosesAt;

    @Column(name = "twins_release_at", nullable = false)
    private Instant twinsReleaseAt;

    @Column(nullable = false)
    private String timezone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CampaignStatus status = CampaignStatus.DRAFT;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Campaign(String name, String slug, Instant startsAt, Instant registrationEndsAt,
            Instant matchingClosesAt, Instant twinsReleaseAt, String timezone) {
        this.name = name;
        this.slug = slug;
        this.startsAt = startsAt;
        this.registrationEndsAt = registrationEndsAt;
        this.matchingClosesAt = matchingClosesAt;
        this.twinsReleaseAt = twinsReleaseAt;
        this.timezone = timezone;
    }

    public void update(String name, Instant startsAt, Instant registrationEndsAt,
            Instant matchingClosesAt, Instant twinsReleaseAt, String timezone) {
        this.name = name;
        this.startsAt = startsAt;
        this.registrationEndsAt = registrationEndsAt;
        this.matchingClosesAt = matchingClosesAt;
        this.twinsReleaseAt = twinsReleaseAt;
        this.timezone = timezone;
    }

    public void transitionTo(CampaignStatus target) {
        boolean valid = (status == CampaignStatus.DRAFT && target == CampaignStatus.OPEN)
                || (status == CampaignStatus.OPEN && (target == CampaignStatus.CLOSED || target == CampaignStatus.DRAFT))
                || (status == CampaignStatus.CLOSED && target == CampaignStatus.MATCHING)
                || (status == CampaignStatus.MATCHING && target == CampaignStatus.RELEASED)
                || (status == CampaignStatus.RELEASED && target == CampaignStatus.ARCHIVED);
        if (!valid) throw new InvalidCampaignTransitionException(status.name(), target.name());
        this.status = target;
    }
}
