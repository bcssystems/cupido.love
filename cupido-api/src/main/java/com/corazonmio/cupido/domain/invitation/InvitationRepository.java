package com.corazonmio.cupido.domain.invitation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import java.time.Instant;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import com.corazonmio.cupido.domain.invitation.entity.Invitation;

public interface InvitationRepository extends JpaRepository<Invitation, UUID> {
    Optional<Invitation> findByTokenHash(String tokenHash);
    Optional<Invitation> findByInvitationIdAndOwner_UserId(UUID invitationId, UUID ownerId);
    List<Invitation> findByOwner_UserIdOrderByCreatedAtDesc(UUID ownerId);

    @Modifying
    @Query("update Invitation i set i.responseCount = i.responseCount + 1 "
            + "where i.invitationId = :invitationId and i.revokedAt is null "
            + "and i.expiresAt > :now and i.responseCount < i.maxResponses")
    int incrementResponseCountIfAvailable(@Param("invitationId") UUID invitationId, @Param("now") Instant now);
}
