package com.corazonmio.cupido.domain.partner.entity;

import java.time.Instant;
import java.util.UUID;

import com.corazonmio.cupido.domain.identityaccess.user.entity.User;
import com.corazonmio.cupido.domain.partner.enums.PartnerPairStatus;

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
@Table(name = "partner_pairs", uniqueConstraints = @UniqueConstraint(
        name = "uq_partner_pairs_code_hash", columnNames = "code_hash"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PartnerPair {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "pair_id", nullable = false, updatable = false)
    private UUID pairId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_user_id", nullable = false, updatable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_user_id", updatable = false)
    private User partner;

    @Column(name = "code_hash", nullable = false, unique = true, updatable = false)
    private String codeHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PartnerPairStatus status = PartnerPairStatus.PENDING;

    @Column(name = "expires_at", nullable = false, updatable = false)
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "linked_at")
    private Instant linkedAt;

    public PartnerPair(User owner, String codeHash, Instant expiresAt) {
        this.owner = owner;
        this.codeHash = codeHash;
        this.expiresAt = expiresAt;
    }

    public boolean canJoin(Instant now) {
        return status == PartnerPairStatus.PENDING && expiresAt.isAfter(now);
    }

    public void link(User partner, Instant now) {
        this.partner = partner;
        this.status = PartnerPairStatus.ACTIVE;
        this.linkedAt = now;
    }

    public void close() {
        this.status = PartnerPairStatus.CLOSED;
    }
}
