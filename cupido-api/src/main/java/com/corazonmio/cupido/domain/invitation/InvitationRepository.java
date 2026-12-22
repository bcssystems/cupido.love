package com.corazonmio.cupido.domain.invitation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.corazonmio.cupido.domain.invitation.entity.Invitation;

public interface InvitationRepository extends JpaRepository<Invitation, UUID> {
    Optional<Invitation> findByTokenHash(String tokenHash);
    Optional<Invitation> findByInvitationIdAndOwner_UserId(UUID invitationId, UUID ownerId);
    List<Invitation> findByOwner_UserIdOrderByCreatedAtDesc(UUID ownerId);
}
