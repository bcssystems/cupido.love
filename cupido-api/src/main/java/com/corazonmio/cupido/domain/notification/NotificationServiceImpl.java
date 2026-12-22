package com.corazonmio.cupido.domain.notification;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corazonmio.cupido.domain.event.campaign.entity.Campaign;
import com.corazonmio.cupido.domain.identityaccess.user.UserRepository;
import com.corazonmio.cupido.domain.identityaccess.user.entity.User;
import com.corazonmio.cupido.domain.matching.entity.MatchingResult;
import com.corazonmio.cupido.domain.notification.dto.response.NotificationResponse;
import com.corazonmio.cupido.domain.notification.entity.CupidoNotification;
import com.corazonmio.cupido.domain.notification.enums.NotificationType;
import com.corazonmio.cupido.domain.questionnaire.response.QuestionnaireSubmissionRepository;
import com.corazonmio.cupido.domain.questionnaire.response.enums.ResponseSource;
import com.corazonmio.cupido.domain.questionnaire.response.enums.ResponseStatus;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final CupidoNotificationRepository notificationRepository;
    private final UserRepository userRepository;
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
        notificationRepository.saveAll(List.of(
                create(match.getFirstUser(), NotificationType.TWIN_RELEASED,
                        "Tu twin ha sido liberado", "Ya puedes consultar la información autorizada de tu twin.",
                        match.getCampaign().getCampaignId(), match.getMatchId()),
                create(match.getSecondUser(), NotificationType.TWIN_RELEASED,
                        "Tu twin ha sido liberado", "Ya puedes consultar la información autorizada de tu twin.",
                        match.getCampaign().getCampaignId(), match.getMatchId())));
    }

    @Override
    @Transactional
    public void notifyMatchRated(MatchingResult match, UUID raterId, short rating) {
        UUID recipientId = match.getFirstUser().getUserId().equals(raterId)
                ? match.getSecondUser().getUserId() : match.getFirstUser().getUserId();
        notificationRepository.save(create(userRepository.getReferenceById(recipientId), NotificationType.MATCH_RATED,
                "Tu match fue valorado", "Tu twin ha valorado el match con " + rating + " de 5.",
                match.getCampaign().getCampaignId(), match.getMatchId()));
    }

    @Override
    @Transactional
    public void notifyCampaignChanged(Campaign campaign, String changeDescription) {
        List<CupidoNotification> notifications = submissionRepository
                .findDistinctTargetUser_UserIdByCampaign_CampaignIdAndSourceAndStatus(
                        campaign.getCampaignId(), ResponseSource.SELF, ResponseStatus.SUBMITTED)
                .stream()
                .map(userId -> create(userRepository.getReferenceById(userId), NotificationType.CAMPAIGN_CHANGED,
                        "La campaña ha cambiado", changeDescription, campaign.getCampaignId(), null))
                .toList();
        notificationRepository.saveAll(notifications);
    }

    private CupidoNotification create(User user, NotificationType type, String title, String body,
            UUID campaignId, UUID matchId) {
        return new CupidoNotification(user, type, title, body, campaignId, matchId);
    }
}
