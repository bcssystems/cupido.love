package com.corazonmio.cupido.domain.matching;

import java.time.Instant;
import java.util.UUID;

public interface TwinReleaseService {
    int releaseDueCampaign(UUID campaignId, Instant now);
    int releaseDueCampaigns(Instant now);
}
