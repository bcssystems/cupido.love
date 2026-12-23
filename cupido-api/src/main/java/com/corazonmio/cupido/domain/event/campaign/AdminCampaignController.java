package com.corazonmio.cupido.domain.event.campaign;

import java.util.UUID;
import java.util.List;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.corazonmio.cupido.domain.event.campaign.dto.request.CampaignTransitionRequest;
import com.corazonmio.cupido.domain.event.campaign.dto.request.CreateCampaignRequest;
import com.corazonmio.cupido.domain.event.campaign.dto.request.UpdateCampaignRequest;
import com.corazonmio.cupido.domain.event.campaign.dto.response.CampaignResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/campaigns")
public class AdminCampaignController {
    private final CampaignService campaignService;

    @PostMapping
    public CampaignResponse create(@Valid @RequestBody CreateCampaignRequest request) {
        return CampaignResponse.from(campaignService.create(request.toCommand()));
    }

    @GetMapping
    public List<CampaignResponse> list() {
        return campaignService.getAll().stream().map(CampaignResponse::from).toList();
    }

    @GetMapping("/{campaignId}")
    public CampaignResponse get(@PathVariable UUID campaignId) {
        return CampaignResponse.from(campaignService.getById(campaignId));
    }

    @PutMapping("/{campaignId}")
    public CampaignResponse update(@PathVariable UUID campaignId,
            @Valid @RequestBody UpdateCampaignRequest request) {
        return CampaignResponse.from(campaignService.update(campaignId, request.toCommand()));
    }

    @PostMapping("/{campaignId}/transition")
    public CampaignResponse transition(@PathVariable UUID campaignId,
            @Valid @RequestBody CampaignTransitionRequest request) {
        return CampaignResponse.from(campaignService.transition(campaignId, request.status()));
    }
}
