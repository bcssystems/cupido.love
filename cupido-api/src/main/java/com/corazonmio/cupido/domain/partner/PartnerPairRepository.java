package com.corazonmio.cupido.domain.partner;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.corazonmio.cupido.domain.partner.entity.PartnerPair;

public interface PartnerPairRepository extends JpaRepository<PartnerPair, UUID> {
    Optional<PartnerPair> findByCodeHash(String codeHash);
    List<PartnerPair> findByOwner_UserIdOrPartner_UserIdOrderByCreatedAtDesc(UUID ownerId, UUID partnerId);
}
