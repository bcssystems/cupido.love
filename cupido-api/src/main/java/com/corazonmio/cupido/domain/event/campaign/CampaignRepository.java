package com.corazonmio.cupido.domain.event.campaign;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.corazonmio.cupido.domain.event.campaign.entity.Campaign;
import com.corazonmio.cupido.domain.event.campaign.enums.CampaignStatus;

public interface CampaignRepository extends JpaRepository<Campaign, UUID> {
    Optional<Campaign> findBySlug(String slug);
    Optional<Campaign> findFirstByStatusOrderByStartsAtDesc(CampaignStatus status);
    boolean existsBySlug(String slug);
}
