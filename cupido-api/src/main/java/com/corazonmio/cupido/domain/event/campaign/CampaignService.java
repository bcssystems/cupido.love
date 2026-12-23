package com.corazonmio.cupido.domain.event.campaign;

import java.util.UUID;
import java.util.List;

import com.corazonmio.cupido.domain.event.campaign.entity.Campaign;
import com.corazonmio.cupido.domain.event.campaign.enums.CampaignStatus;
import com.corazonmio.cupido.domain.event.campaign.record.CreateCampaignCommand;
import com.corazonmio.cupido.domain.event.campaign.record.UpdateCampaignCommand;

public interface CampaignService {
    Campaign create(CreateCampaignCommand command);
    Campaign update(UUID campaignId, UpdateCampaignCommand command);
    Campaign getActive();
    Campaign getBySlug(String slug);
    Campaign transition(UUID campaignId, CampaignStatus target);
    Campaign getById(UUID campaignId);
    List<Campaign> getAll();
}
