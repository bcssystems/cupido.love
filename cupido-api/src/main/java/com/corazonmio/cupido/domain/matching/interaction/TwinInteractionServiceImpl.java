package com.corazonmio.cupido.domain.matching.interaction;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corazonmio.cupido.domain.identityaccess.user.UserService;
import com.corazonmio.cupido.domain.audit.AuditService;
import com.corazonmio.cupido.domain.audit.enums.AuditAction;
import com.corazonmio.cupido.domain.matching.MatchingResultRepository;
import com.corazonmio.cupido.domain.matching.dto.response.TwinResponse;
import com.corazonmio.cupido.domain.matching.entity.MatchingResult;
import com.corazonmio.cupido.domain.matching.enums.MatchingResultStatus;
import com.corazonmio.cupido.domain.matching.interaction.dto.request.RateTwinRequest;
import com.corazonmio.cupido.domain.matching.interaction.exception.TwinInteractionException;
import com.corazonmio.cupido.domain.notification.NotificationService;
import com.corazonmio.cupido.domain.profile.ProfileRepository;
import com.corazonmio.cupido.domain.profile.entity.UserProfile;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TwinInteractionServiceImpl implements TwinInteractionService {
    private final MatchingResultRepository matchingResultRepository;
    private final ProfileRepository profileRepository;
    private final UserService userService;
    private final UserBlockRepository userBlockRepository;
    private final TwinReportRepository twinReportRepository;
    private final TwinRatingRepository twinRatingRepository;
    private final NotificationService notificationService;
    private final AuditService auditService;

    @Override
    @Transactional(readOnly = true)
    public List<TwinResponse> listReleasedTwins(UUID userId, UUID campaignId) {
        UserProfile ownProfile = profileRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new TwinInteractionException(HttpStatus.NOT_FOUND, "User profile not found"));
        return matchingResultRepository.findReleasedForUser(campaignId, userId, MatchingResultStatus.RELEASED)
                .stream()
                .filter(match -> !isBlocked(userId, counterpartId(match, userId)))
                .map(match -> toResponse(match, userId, ownProfile))
                .toList();
    }

    @Override
    @Transactional
    public void block(UUID userId, UUID matchId) {
        MatchingResult match = findParticipantMatch(userId, matchId);
        UUID counterpartId = counterpartId(match, userId);
        if (!userBlockRepository.existsByBlocker_UserIdAndBlocked_UserId(userId, counterpartId)) {
            userBlockRepository.save(new com.corazonmio.cupido.domain.matching.interaction.entity.UserBlock(
                    userService.getUserByIdOrThrow(userId), userService.getUserByIdOrThrow(counterpartId)));
            auditService.record(userId, AuditAction.TWIN_BLOCKED, "MATCHING_RESULT", matchId);
        }
    }

    @Override
    @Transactional
    public void report(UUID userId, UUID matchId, String reason) {
        MatchingResult match = findParticipantMatch(userId, matchId);
        if (twinReportRepository.findByMatch_MatchIdAndReporter_UserId(matchId, userId).isPresent()) {
            throw new TwinInteractionException(HttpStatus.CONFLICT, "This twin has already been reported");
        }
        twinReportRepository.save(new com.corazonmio.cupido.domain.matching.interaction.entity.TwinReport(
                match, userService.getUserByIdOrThrow(userId), reason.trim()));
        auditService.record(userId, AuditAction.TWIN_REPORTED, "MATCHING_RESULT", matchId);
    }

    @Override
    @Transactional
    public void rate(UUID userId, UUID matchId, short rating) {
        MatchingResult match = findParticipantMatch(userId, matchId);
        var existing = twinRatingRepository.findByMatch_MatchIdAndRater_UserId(matchId, userId);
        if (existing.isPresent()) existing.get().update(rating);
        else twinRatingRepository.save(new com.corazonmio.cupido.domain.matching.interaction.entity.TwinRating(
                match, userService.getUserByIdOrThrow(userId), rating));
        notificationService.notifyMatchRated(match, userId, rating);
        auditService.record(userId, AuditAction.TWIN_RATED, "MATCHING_RESULT", matchId);
    }

    private TwinResponse toResponse(MatchingResult match, UUID userId, UserProfile ownProfile) {
        UUID counterpartId = counterpartId(match, userId);
        UserProfile counterpart = profileRepository.findByUser_UserId(counterpartId)
                .orElseThrow(() -> new TwinInteractionException(HttpStatus.NOT_FOUND, "Twin profile not found"));
        String instagram = null;
        if (ownProfile.isSensitiveDataConsent() && ownProfile.isInstagramVisible()
                && counterpart.isSensitiveDataConsent() && counterpart.isInstagramVisible()
                && counterpart.getInstagramUsername() != null && !counterpart.getInstagramUsername().isBlank()) {
            instagram = counterpart.getInstagramUsername();
        }
        return TwinResponse.from(match, counterpart, instagram);
    }

    private MatchingResult findParticipantMatch(UUID userId, UUID matchId) {
        MatchingResult match = matchingResultRepository.findByMatchIdAndStatus(matchId, MatchingResultStatus.RELEASED)
                .orElseThrow(() -> new TwinInteractionException(HttpStatus.NOT_FOUND, "Released twin not found"));
        if (!match.getFirstUser().getUserId().equals(userId) && !match.getSecondUser().getUserId().equals(userId)) {
            throw new TwinInteractionException(HttpStatus.NOT_FOUND, "Released twin not found");
        }
        return match;
    }

    private UUID counterpartId(MatchingResult match, UUID userId) {
        return match.getFirstUser().getUserId().equals(userId)
                ? match.getSecondUser().getUserId() : match.getFirstUser().getUserId();
    }

    private boolean isBlocked(UUID userId, UUID counterpartId) {
        return userBlockRepository.existsByBlocker_UserIdAndBlocked_UserId(userId, counterpartId)
                || userBlockRepository.existsByBlocker_UserIdAndBlocked_UserId(counterpartId, userId);
    }
}
