package com.corazonmio.cupido.domain.invitation;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corazonmio.cupido.domain.event.campaign.CampaignRepository;
import com.corazonmio.cupido.domain.audit.AuditService;
import com.corazonmio.cupido.domain.audit.enums.AuditAction;
import com.corazonmio.cupido.domain.event.campaign.enums.CampaignStatus;
import com.corazonmio.cupido.domain.event.campaign.exception.CampaignNotFoundException;
import com.corazonmio.cupido.domain.identityaccess.token.TokenService;
import com.corazonmio.cupido.domain.identityaccess.user.UserService;
import com.corazonmio.cupido.domain.invitation.dto.request.CreateInvitationRequest;
import com.corazonmio.cupido.domain.invitation.dto.response.InvitationPreviewResponse;
import com.corazonmio.cupido.domain.invitation.dto.response.InvitationResponse;
import com.corazonmio.cupido.domain.invitation.entity.Invitation;
import com.corazonmio.cupido.domain.invitation.exception.InvalidInvitationException;
import com.corazonmio.cupido.domain.invitation.exception.InvitationNotFoundException;
import com.corazonmio.cupido.infrastructure.config.FrontendProperties;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InvitationServiceImpl implements InvitationService {
    private static final SecureRandom RANDOM = new SecureRandom();

    private final InvitationRepository invitationRepository;
    private final CampaignRepository campaignRepository;
    private final UserService userService;
    private final TokenService tokenService;
    private final FrontendProperties frontend;
    private final AuditService auditService;

    @Override
    @Transactional
    public InvitationResponse create(UUID ownerId, CreateInvitationRequest request) {
        var campaign = campaignRepository.findById(request.campaignId())
                .orElseThrow(() -> new CampaignNotFoundException(request.campaignId()));
        Instant now = Instant.now();

        if (campaign.getStatus() != CampaignStatus.OPEN) {
            throw new InvalidInvitationException("Invitations can only be created for open campaigns");
        }
        if (!request.expiresAt().isAfter(now) || request.expiresAt().isAfter(campaign.getRegistrationEndsAt())) {
            throw new InvalidInvitationException("Invitation expiration must be before campaign registration closes");
        }

        String rawToken = generateToken();
        Invitation invitation = new Invitation(
                userService.getUserByIdOrThrow(ownerId),
                campaign,
                tokenService.hashToken(rawToken),
                request.expiresAt(),
                request.maxResponses());
        Invitation saved = invitationRepository.save(invitation);
        auditService.record(ownerId, AuditAction.INVITATION_CREATED, "INVITATION", saved.getInvitationId());
        return InvitationResponse.from(saved, buildInvitationUrl(rawToken));
    }

    @Override
    @Transactional
    public InvitationResponse share(UUID ownerId, UUID invitationId) {
        Invitation invitation = invitationRepository.findByInvitationIdAndOwner_UserId(invitationId, ownerId)
                .orElseThrow(() -> new InvitationNotFoundException(invitationId));
        if (!invitation.isAvailable(Instant.now())) throw new InvitationNotFoundException(invitationId);
        String rawToken = generateToken();
        invitation.replaceTokenHash(tokenService.hashToken(rawToken));
        return InvitationResponse.from(invitation, buildInvitationUrl(rawToken));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvitationResponse> list(UUID ownerId) {
        return invitationRepository.findByOwner_UserIdOrderByCreatedAtDesc(ownerId)
                .stream()
                .map(InvitationResponse::withoutToken)
                .toList();
    }

    @Override
    @Transactional
    public void revoke(UUID ownerId, UUID invitationId) {
        Invitation invitation = invitationRepository.findByInvitationIdAndOwner_UserId(invitationId, ownerId)
                .orElseThrow(() -> new InvitationNotFoundException(invitationId));
        if (invitation.getRevokedAt() == null) invitation.revoke(Instant.now());
        auditService.record(ownerId, AuditAction.INVITATION_REVOKED, "INVITATION", invitationId);
    }

    @Override
    @Transactional(readOnly = true)
    public InvitationPreviewResponse preview(String rawToken) {
        if (rawToken == null || rawToken.length() < 32 || rawToken.length() > 200) {
            throw new InvitationNotFoundException();
        }
        Invitation invitation = invitationRepository.findByTokenHash(tokenService.hashToken(rawToken))
                .orElseThrow(InvitationNotFoundException::new);
        if (!invitation.isAvailable(Instant.now()) || invitation.getCampaign().getStatus() != CampaignStatus.OPEN) {
            throw new InvitationNotFoundException();
        }
        return InvitationPreviewResponse.from(invitation);
    }

    private String generateToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String buildInvitationUrl(String rawToken) {
        String baseUrl = frontend.baseUrl().replaceAll("/+$", "");
        String path = frontend.invitationPath().replace("{token}", rawToken);
        return baseUrl + (path.startsWith("/") ? path : "/" + path);
    }
}
