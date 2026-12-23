package com.corazonmio.cupido.domain.event.campaign;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.corazonmio.cupido.domain.event.campaign.entity.Campaign;
import com.corazonmio.cupido.domain.event.campaign.enums.CampaignStatus;

public interface CampaignRepository extends JpaRepository<Campaign, UUID> {
    Optional<Campaign> findBySlug(String slug);
    Optional<Campaign> findFirstByStatusOrderByStartsAtDesc(CampaignStatus status);
    boolean existsBySlug(String slug);
    List<Campaign> findAllByOrderByStartsAtDesc();

    List<Campaign> findByStatusAndTwinsReleaseAtLessThanEqual(CampaignStatus status, java.time.Instant now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Campaign c where c.campaignId = :campaignId")
    Optional<Campaign> findByIdForUpdate(@Param("campaignId") UUID campaignId);
}
