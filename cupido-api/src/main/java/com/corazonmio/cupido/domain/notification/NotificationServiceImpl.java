package com.corazonmio.cupido.domain.notification;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corazonmio.cupido.domain.event.campaign.entity.Campaign;
import com.corazonmio.cupido.domain.identityaccess.user.UserService;
import com.corazonmio.cupido.domain.matching.entity.MatchingResult;
import com.corazonmio.cupido.domain.notification.dto.response.NotificationResponse;
import com.corazonmio.cupido.domain.notification.entity.CupidoNotification;
import com.corazonmio.cupido.domain.notification.enums.NotificationType;
import com.corazonmio.cupido.domain.questionnaire.response.QuestionnaireSubmissionRepository;
import com.corazonmio.cupido.domain.questionnaire.response.enums.ResponseSource;
import com.corazonmio.cupido.domain.questionnaire.response.enums.ResponseStatus;
import com.corazonmio.cupido.shared.exception.AppException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final CupidoNotificationRepository notificationRepository;
    private final UserService userService;
    private final QuestionnaireSubmissionRepository submissionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> listForUser(UUID userId) {
        return notificationRepository.findByUser_UserIdOrderByCreatedAtDesc(userId)
                .stream().map(NotificationResponse::from).toList();
    }

    @Override
    @Transactional
    public void markRead(UUID userId, UUID notificationId) {
        CupidoNotification notification = notificationRepository
                .findByNotificationIdAndUser_UserId(notificationId, userId)
                .orElseThrow(() -> new NotificationNotFoundException());
        notification.markRead(Instant.now());
    }

    @Override
    @Transactional
    public void notifyTwinReleased(MatchingResult match) {
        create(match.getFirstUser().getUserId(), NotificationType.TWIN_RELEASED,
                "Tu twin ha sido liberado", "Ya puedes consultar la información autorizada de tu twin.",
                match.getCampaign().getCampaignId(), match.getMatchId());
        create(match.getSecondUser().getUserId(), NotificationType.TWIN_RELEASED,
                "Tu twin ha sido liberado", "Ya puedes consultar la información autorizada de tu twin.",
                match.getCampaign().getCampaignId(), match.getMatchId());
    }

    @Override
    @Transactional
    public void notifyMatchRated(MatchingResult match, UUID raterId, short rating) {
        UUID recipientId = match.getFirstUser().getUserId().equals(raterId)
                ? match.getSecondUser().getUserId() : match.getFirstUser().getUserId();
        create(recipientId, NotificationType.MATCH_RATED, "Tu match fue valorado",
                "Tu twin ha valorado el match con " + rating + " de 5.",
                match.getCampaign().getCampaignId(), match.getMatchId());
    }

    @Override
    @Transactional
    public void notifyCampaignChanged(Campaign campaign, String changeDescription) {
        submissionRepository.findDistinctTargetUser_UserIdByCampaign_CampaignIdAndSourceAndStatus(
                        campaign.getCampaignId(), ResponseSource.SELF, ResponseStatus.SUBMITTED)
                .forEach(userId -> create(userId, NotificationType.CAMPAIGN_CHANGED,
                        "La campaña ha cambiado", changeDescription, campaign.getCampaignId(), null));
    }

    private void create(UUID userId, NotificationType type, String title, String body,
            UUID campaignId, UUID matchId) {
        notificationRepository.save(new CupidoNotification(
                userService.getUserByIdOrThrow(userId), type, title, body, campaignId, matchId));
    }
}
