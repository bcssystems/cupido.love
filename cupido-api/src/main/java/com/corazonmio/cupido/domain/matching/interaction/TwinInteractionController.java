package com.corazonmio.cupido.domain.matching.interaction;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.corazonmio.cupido.domain.identityaccess.security.AuthContext;
import com.corazonmio.cupido.domain.matching.dto.response.TwinResponse;
import com.corazonmio.cupido.domain.matching.interaction.dto.request.RateTwinRequest;
import com.corazonmio.cupido.domain.matching.interaction.dto.request.ReportTwinRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users/me")
public class TwinInteractionController {
    private final TwinInteractionService interactionService;

    @GetMapping("/campaigns/{campaignId}/twins")
    public List<TwinResponse> list(@AuthenticationPrincipal AuthContext auth, @PathVariable UUID campaignId) {
        return interactionService.listReleasedTwins(auth.userId(), campaignId);
    }

    @PostMapping("/twins/{matchId}/block")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void block(@AuthenticationPrincipal AuthContext auth, @PathVariable UUID matchId) {
        interactionService.block(auth.userId(), matchId);
    }

    @PostMapping("/twins/{matchId}/report")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void report(@AuthenticationPrincipal AuthContext auth, @PathVariable UUID matchId,
            @Valid @RequestBody ReportTwinRequest request) {
        interactionService.report(auth.userId(), matchId, request.reason());
    }

    @PutMapping("/twins/{matchId}/rating")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void rate(@AuthenticationPrincipal AuthContext auth, @PathVariable UUID matchId,
            @Valid @RequestBody RateTwinRequest request) {
        interactionService.rate(auth.userId(), matchId, request.rating());
    }
}
