package com.corazonmio.cupido.domain.invitation;

import java.util.List;
import java.util.UUID;

import com.corazonmio.cupido.domain.invitation.dto.request.CreateInvitationRequest;
import com.corazonmio.cupido.domain.invitation.dto.response.InvitationPreviewResponse;
import com.corazonmio.cupido.domain.invitation.dto.response.InvitationResponse;

public interface InvitationService {
    InvitationResponse create(UUID ownerId, CreateInvitationRequest request);
    InvitationResponse share(UUID ownerId, UUID invitationId);
    List<InvitationResponse> list(UUID ownerId);
    void revoke(UUID ownerId, UUID invitationId);
    InvitationPreviewResponse preview(String rawToken);
}
