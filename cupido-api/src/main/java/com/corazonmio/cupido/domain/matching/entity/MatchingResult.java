package com.corazonmio.cupido.domain.matching.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.corazonmio.cupido.domain.event.campaign.entity.Campaign;
import com.corazonmio.cupido.domain.identityaccess.user.entity.User;
import com.corazonmio.cupido.domain.matching.enums.MatchingResultStatus;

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
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "matching_results", uniqueConstraints = @UniqueConstraint(
        name = "uq_matching_results_pair", columnNames = { "campaign_id", "first_user_id", "second_user_id" }))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MatchingResult {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "match_id", nullable = false, updatable = false)
    private UUID matchId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "campaign_id", nullable = false, updatable = false)
    private Campaign campaign;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "first_user_id", nullable = false, updatable = false)
    private User firstUser;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "second_user_id", nullable = false, updatable = false)
    private User secondUser;

    @Column(name = "personality_first_to_second", nullable = false, updatable = false, precision = 5, scale = 2)
    private BigDecimal personalityFirstToSecond;
    @Column(name = "values_first_to_second", nullable = false, updatable = false, precision = 5, scale = 2)
    private BigDecimal valuesFirstToSecond;
    @Column(name = "interests_first_to_second", nullable = false, updatable = false, precision = 5, scale = 2)
    private BigDecimal interestsFirstToSecond;
    @Column(name = "expectations_first_to_second", nullable = false, updatable = false, precision = 5, scale = 2)
    private BigDecimal expectationsFirstToSecond;
    @Column(name = "lifestyle_first_to_second", nullable = false, updatable = false, precision = 5, scale = 2)
    private BigDecimal lifestyleFirstToSecond;
    @Column(name = "dating_first_to_second", nullable = false, updatable = false, precision = 5, scale = 2)
    private BigDecimal datingFirstToSecond;

    @Column(name = "personality_second_to_first", nullable = false, updatable = false, precision = 5, scale = 2)
    private BigDecimal personalitySecondToFirst;
    @Column(name = "values_second_to_first", nullable = false, updatable = false, precision = 5, scale = 2)
    private BigDecimal valuesSecondToFirst;
    @Column(name = "interests_second_to_first", nullable = false, updatable = false, precision = 5, scale = 2)
    private BigDecimal interestsSecondToFirst;
    @Column(name = "expectations_second_to_first", nullable = false, updatable = false, precision = 5, scale = 2)
    private BigDecimal expectationsSecondToFirst;
    @Column(name = "lifestyle_second_to_first", nullable = false, updatable = false, precision = 5, scale = 2)
    private BigDecimal lifestyleSecondToFirst;
    @Column(name = "dating_second_to_first", nullable = false, updatable = false, precision = 5, scale = 2)
    private BigDecimal datingSecondToFirst;

    @Column(name = "score_first_to_second", nullable = false, updatable = false, precision = 5, scale = 2)
    private BigDecimal scoreFirstToSecond;
    @Column(name = "score_second_to_first", nullable = false, updatable = false, precision = 5, scale = 2)
    private BigDecimal scoreSecondToFirst;
    @Column(name = "final_score", nullable = false, updatable = false, precision = 5, scale = 2)
    private BigDecimal finalScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MatchingResultStatus status = MatchingResultStatus.CALCULATED;

    @Column(name = "calculated_at", nullable = false, updatable = false)
    private Instant calculatedAt = Instant.now();

    @Column(name = "released_at")
    private Instant releasedAt;

    public MatchingResult(Campaign campaign, User firstUser, User secondUser,
            DirectionalScore firstToSecond, DirectionalScore secondToFirst,
            BigDecimal finalScore) {
        this.campaign = campaign;
        this.firstUser = firstUser;
        this.secondUser = secondUser;
        this.personalityFirstToSecond = firstToSecond.personality();
        this.valuesFirstToSecond = firstToSecond.values();
        this.interestsFirstToSecond = firstToSecond.interests();
        this.expectationsFirstToSecond = firstToSecond.expectations();
        this.lifestyleFirstToSecond = firstToSecond.lifestyle();
        this.datingFirstToSecond = firstToSecond.datingPreferences();
        this.personalitySecondToFirst = secondToFirst.personality();
        this.valuesSecondToFirst = secondToFirst.values();
        this.interestsSecondToFirst = secondToFirst.interests();
        this.expectationsSecondToFirst = secondToFirst.expectations();
        this.lifestyleSecondToFirst = secondToFirst.lifestyle();
        this.datingSecondToFirst = secondToFirst.datingPreferences();
        this.scoreFirstToSecond = firstToSecond.total();
        this.scoreSecondToFirst = secondToFirst.total();
        this.finalScore = finalScore;
    }

    public void release(Instant now) {
        if (status == MatchingResultStatus.RELEASED) return;
        status = MatchingResultStatus.RELEASED;
        releasedAt = now;
    }
}
