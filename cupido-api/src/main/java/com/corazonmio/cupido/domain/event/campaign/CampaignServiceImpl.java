package com.corazonmio.cupido.domain.event.campaign;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Locale;
import java.util.UUID;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corazonmio.cupido.domain.event.campaign.entity.Campaign;
import com.corazonmio.cupido.domain.event.campaign.enums.CampaignStatus;
import com.corazonmio.cupido.domain.event.campaign.exception.CampaignNotFoundException;
import com.corazonmio.cupido.domain.event.campaign.exception.InvalidCampaignException;
import com.corazonmio.cupido.domain.event.campaign.record.CreateCampaignCommand;
import com.corazonmio.cupido.domain.event.campaign.record.UpdateCampaignCommand;
import com.corazonmio.cupido.domain.notification.NotificationService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CampaignServiceImpl implements CampaignService {
    private final CampaignRepository campaignRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public Campaign create(CreateCampaignCommand command) {
        String slug = normalizeSlug(command.slug());
        if (campaignRepository.existsBySlug(slug)) {
            throw new InvalidCampaignException("Campaign slug already exists: " + slug);
        }
        validate(command.name(), command.startsAt(), command.registrationEndsAt(),
                command.matchingClosesAt(), command.twinsReleaseAt(), command.timezone());
        return campaignRepository.save(new Campaign(
                command.name().trim(), slug, command.startsAt(), command.registrationEndsAt(),
                command.matchingClosesAt(), command.twinsReleaseAt(), command.timezone().trim()));
    }

    @Override
    @Transactional
    public Campaign update(UUID campaignId, UpdateCampaignCommand command) {
        Campaign campaign = findById(campaignId);
        if (campaign.getStatus() == CampaignStatus.RELEASED || campaign.getStatus() == CampaignStatus.ARCHIVED) {
            throw new InvalidCampaignException("Released or archived campaigns cannot be modified");
        }
        validate(command.name(), command.startsAt(), command.registrationEndsAt(),
                command.matchingClosesAt(), command.twinsReleaseAt(), command.timezone());
        campaign.update(command.name().trim(), command.startsAt(), command.registrationEndsAt(),
                command.matchingClosesAt(), command.twinsReleaseAt(), command.timezone().trim());
        notificationService.notifyCampaignChanged(campaign, "Se actualizaron los datos importantes de la campaña.");
        return campaign;
    }

    @Override
    @Transactional(readOnly = true)
    public Campaign getActive() {
        return campaignRepository.findFirstByStatusOrderByStartsAtDesc(CampaignStatus.OPEN)
                .orElseThrow(() -> new CampaignNotFoundException("active"));
    }

    @Override
    @Transactional(readOnly = true)
    public Campaign getBySlug(String slug) {
        Campaign campaign = campaignRepository.findBySlug(slug.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new CampaignNotFoundException(slug));
        if (campaign.getStatus() == CampaignStatus.DRAFT || campaign.getStatus() == CampaignStatus.ARCHIVED) {
            throw new CampaignNotFoundException(slug);
        }
        return campaign;
    }

    @Override
    @Transactional
    public Campaign transition(UUID campaignId, CampaignStatus target) {
        Campaign campaign = findById(campaignId);
        campaign.transitionTo(target);
        notificationService.notifyCampaignChanged(campaign,
                "El estado de la campaña cambió a " + target.name() + ".");
        return campaign;
    }

    @Override
    @Transactional(readOnly = true)
    public Campaign getById(UUID campaignId) {
        return findById(campaignId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Campaign> getAll() {
        return campaignRepository.findAllByOrderByStartsAtDesc();
    }

    private Campaign findById(UUID campaignId) {
        return campaignRepository.findById(campaignId)
                .orElseThrow(() -> new CampaignNotFoundException(campaignId));
    }

    private void validate(String name, Instant startsAt, Instant registrationEndsAt,
            Instant matchingClosesAt, Instant twinsReleaseAt, String timezone) {
        if (name == null || name.isBlank() || name.trim().length() > 150) {
            throw new InvalidCampaignException("Campaign name is required and must be at most 150 characters");
        }
        if (startsAt == null || registrationEndsAt == null || matchingClosesAt == null || twinsReleaseAt == null) {
            throw new InvalidCampaignException("All campaign dates are required");
        }
        if (!startsAt.isBefore(registrationEndsAt)
                || registrationEndsAt.isAfter(matchingClosesAt)
                || matchingClosesAt.isAfter(twinsReleaseAt)) {
            throw new InvalidCampaignException("Campaign dates are not in chronological order");
        }
        try {
            ZoneId.of(timezone);
        } catch (Exception ex) {
            throw new InvalidCampaignException("Invalid campaign timezone: " + timezone);
        }
    }

    private String normalizeSlug(String slug) {
        if (slug == null || slug.isBlank()) {
            throw new InvalidCampaignException("Campaign slug is required");
        }
        String normalized = slug.trim().toLowerCase(Locale.ROOT);
        if (!normalized.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
            throw new InvalidCampaignException("Campaign slug must contain only lowercase letters, numbers and hyphens");
        }
        return normalized;
    }
}
