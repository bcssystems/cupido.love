package com.corazonmio.cupido.domain.matching;

import java.time.Instant;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TwinReleaseScheduler {
    private final TwinReleaseService twinReleaseService;

    @Scheduled(fixedDelayString = "${app.matching.release.poll-interval:60000}")
    public void releaseDueTwins() {
        twinReleaseService.releaseDueCampaigns(Instant.now());
    }
}
