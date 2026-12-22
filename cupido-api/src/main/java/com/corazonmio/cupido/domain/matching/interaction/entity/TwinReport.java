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
@Table(name = "twin_reports", uniqueConstraints = @UniqueConstraint(
        name = "uq_twin_reports_reporter_match", columnNames = { "match_id", "reporter_user_id" }))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TwinReport {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "report_id", nullable = false, updatable = false)
    private UUID reportId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id", nullable = false, updatable = false)
    private MatchingResult match;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_user_id", nullable = false, updatable = false)
    private User reporter;

    @Column(nullable = false, updatable = false, length = 1000)
    private String reason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public TwinReport(MatchingResult match, User reporter, String reason) {
        this.match = match;
        this.reporter = reporter;
        this.reason = reason;
    }
}
