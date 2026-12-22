package com.corazonmio.cupido.domain.event.campaign;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.corazonmio.cupido.domain.event.campaign.dto.response.CampaignResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/campaigns")
public class CampaignController {
    private final CampaignService campaignService;

    @GetMapping("/active")
    public CampaignResponse getActive() {
        return CampaignResponse.from(campaignService.getActive());
    }

    @GetMapping("/{slug}")
    public CampaignResponse getBySlug(@PathVariable String slug) {
        return CampaignResponse.from(campaignService.getBySlug(slug));
    }
}
