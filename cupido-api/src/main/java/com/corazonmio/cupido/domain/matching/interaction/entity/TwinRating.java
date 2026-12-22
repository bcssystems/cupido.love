package com.corazonmio.cupido.domain.matching.interaction.entity;

import java.time.Instant;
import java.util.UUID;

import com.corazonmio.cupido.domain.identityaccess.user.entity.User;
import com.corazonmio.cupido.domain.matching.entity.MatchingResult;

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
@Table(name = "twin_ratings", uniqueConstraints = @UniqueConstraint(
        name = "uq_twin_ratings_rater_match", columnNames = { "match_id", "rater_user_id" }))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TwinRating {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "rating_id", nullable = false, updatable = false)
    private UUID ratingId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id", nullable = false, updatable = false)
    private MatchingResult match;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rater_user_id", nullable = false, updatable = false)
    private User rater;

    @Column(nullable = false)
    private short rating;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public TwinRating(MatchingResult match, User rater, short rating) {
        this.match = match;
        this.rater = rater;
        this.rating = rating;
    }

    public void update(short rating) {
        this.rating = rating;
        this.updatedAt = Instant.now();
    }
}
