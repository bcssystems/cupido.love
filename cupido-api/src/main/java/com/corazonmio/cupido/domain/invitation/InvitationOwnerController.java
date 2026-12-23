package com.corazonmio.cupido.domain.invitation;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.corazonmio.cupido.domain.identityaccess.security.AuthContext;
import com.corazonmio.cupido.domain.invitation.dto.request.CreateInvitationRequest;
import com.corazonmio.cupido.domain.invitation.dto.response.InvitationResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users/me/invitations")
public class InvitationOwnerController {
    private final InvitationService invitationService;

    @PostMapping
    public InvitationResponse create(@AuthenticationPrincipal AuthContext auth,
            @Valid @RequestBody CreateInvitationRequest request) {
        return invitationService.create(auth.userId(), request);
    }

    @GetMapping
    public List<InvitationResponse> list(@AuthenticationPrincipal AuthContext auth) {
        return invitationService.list(auth.userId());
    }

    @PostMapping("/{invitationId}/share")
    public InvitationResponse share(@AuthenticationPrincipal AuthContext auth, @PathVariable UUID invitationId) {
        return invitationService.share(auth.userId(), invitationId);
    }

    @DeleteMapping("/{invitationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revoke(@AuthenticationPrincipal AuthContext auth, @PathVariable UUID invitationId) {
        invitationService.revoke(auth.userId(), invitationId);
    }
}
