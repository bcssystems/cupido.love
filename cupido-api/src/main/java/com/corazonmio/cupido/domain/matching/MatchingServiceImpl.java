package com.corazonmio.cupido.domain.matching;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corazonmio.cupido.domain.event.campaign.CampaignRepository;
import com.corazonmio.cupido.domain.event.campaign.enums.CampaignStatus;
import com.corazonmio.cupido.domain.event.campaign.exception.CampaignNotFoundException;
import com.corazonmio.cupido.domain.matching.entity.DirectionalScore;
import com.corazonmio.cupido.domain.matching.entity.MatchingResult;
import com.corazonmio.cupido.domain.matching.exception.InvalidMatchingException;
import com.corazonmio.cupido.domain.matching.eligibility.MatchingEligibilityService;
import com.corazonmio.cupido.domain.profile.ProfileRepository;
import com.corazonmio.cupido.domain.profile.entity.UserProfile;
import com.corazonmio.cupido.domain.questionnaire.response.QuestionnaireSubmissionRepository;
import com.corazonmio.cupido.domain.questionnaire.response.entity.QuestionnaireAnswer;
import com.corazonmio.cupido.domain.questionnaire.response.entity.QuestionnaireSubmission;
import com.corazonmio.cupido.domain.questionnaire.response.enums.ResponseSource;
import com.corazonmio.cupido.domain.questionnaire.response.enums.ResponseStatus;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MatchingServiceImpl implements MatchingService {
    private static final int RESULT_BATCH_SIZE = 500;
    private final MatchingResultRepository matchingResultRepository;
    private final CampaignRepository campaignRepository;
    private final ProfileRepository profileRepository;
    private final QuestionnaireSubmissionRepository submissionRepository;
    private final MatchingEligibilityService eligibilityService;
    private final MatchingScoreStrategy scoreStrategy;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public MatchingResult calculatePair(UUID campaignId, UUID firstUserId, UUID secondUserId,
            LocalDate referenceDate) {
        if (firstUserId.equals(secondUserId)) {
            throw new InvalidMatchingException("A user cannot match with themselves");
        }
        UUID canonicalFirst = firstUserId.compareTo(secondUserId) < 0 ? firstUserId : secondUserId;
        UUID canonicalSecond = firstUserId.compareTo(secondUserId) < 0 ? secondUserId : firstUserId;
        return calculateCanonicalPair(campaignId, canonicalFirst, canonicalSecond, referenceDate);
    }

    @Override
    @Transactional
    public int calculateCampaign(UUID campaignId, LocalDate referenceDate) {
        var campaign = campaignRepository.findByIdForUpdate(campaignId)
                .orElseThrow(() -> new CampaignNotFoundException(campaignId));
        requireMatchingStatus(campaign.getStatus());

        List<QuestionnaireSubmission> submissions = submissionRepository
                .findByCampaign_CampaignIdAndSourceAndStatusOrderBySubmittedAtAsc(
                        campaignId, ResponseSource.SELF, ResponseStatus.SUBMITTED);
        Map<UUID, MatchingParticipant> participants = new HashMap<>();
        for (QuestionnaireSubmission submission : submissions) {
            UUID userId = submission.getTargetUser().getUserId();
            participants.putIfAbsent(userId, participant(submission));
        }
        List<UUID> participantIds = participants.keySet().stream().sorted().toList();
        if (participantIds.isEmpty()) return 0;
        Map<UUID, UserProfile> profiles = new HashMap<>();
        for (UserProfile profile : profileRepository.findByUser_UserIdIn(participantIds)) {
            profiles.put(profile.getUser().getUserId(), profile);
        }
        Set<String> existingPairs = new HashSet<>();
        matchingResultRepository.findPairIdsByCampaignId(campaignId).forEach(pair ->
                existingPairs.add(pairKey(pair.getFirstUserId(), pair.getSecondUserId())));
        List<MatchingResult> newResults = new java.util.ArrayList<>();
        int calculated = 0;
        for (int first = 0; first < participantIds.size(); first++) {
            for (int second = first + 1; second < participantIds.size(); second++) {
                UUID firstId = participantIds.get(first);
                UUID secondId = participantIds.get(second);
                if (existingPairs.contains(pairKey(firstId, secondId))) continue;
                UserProfile firstProfile = profiles.get(firstId);
                UserProfile secondProfile = profiles.get(secondId);
                if (firstProfile == null || secondProfile == null) continue;
                var eligibility = eligibilityService.evaluate(firstProfile, secondProfile, referenceDate);
                if (!eligibility.eligible()) continue;
                newResults.add(buildResult(campaign, firstProfile, secondProfile,
                        participants.get(firstId), participants.get(secondId)));
                calculated++;
                if (newResults.size() >= RESULT_BATCH_SIZE) {
                    matchingResultRepository.saveAll(newResults);
                    newResults.clear();
                }
            }
        }
        matchingResultRepository.saveAll(newResults);
        return calculated;
    }

    private MatchingResult calculateCanonicalPair(UUID campaignId, UUID firstUserId, UUID secondUserId,
            LocalDate referenceDate) {
        var campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new CampaignNotFoundException(campaignId));
        requireMatchingStatus(campaign.getStatus());

        MatchingResult existing = matchingResultRepository
                .findByCampaign_CampaignIdAndFirstUser_UserIdAndSecondUser_UserId(
                        campaignId, firstUserId, secondUserId).orElse(null);
        if (existing != null) return existing;

        UserProfile firstProfile = profileRepository.findByUser_UserId(firstUserId)
                .orElseThrow(() -> new InvalidMatchingException("First user profile is not available"));
        UserProfile secondProfile = profileRepository.findByUser_UserId(secondUserId)
                .orElseThrow(() -> new InvalidMatchingException("Second user profile is not available"));
        var eligibility = eligibilityService.evaluate(firstProfile, secondProfile, referenceDate);
        if (!eligibility.eligible()) {
            throw new InvalidMatchingException("Pair is not eligible: " + eligibility.reason());
        }

        MatchingParticipant firstParticipant = participant(firstUserId, campaignId);
        MatchingParticipant secondParticipant = participant(secondUserId, campaignId);
        return matchingResultRepository.save(buildResult(campaign, firstProfile, secondProfile,
                firstParticipant, secondParticipant));
    }

    private MatchingResult buildResult(com.corazonmio.cupido.domain.event.campaign.entity.Campaign campaign,
            UserProfile firstProfile, UserProfile secondProfile,
            MatchingParticipant firstParticipant, MatchingParticipant secondParticipant) {
        DirectionalScore firstToSecond = scoreStrategy.score(firstParticipant, secondParticipant);
        DirectionalScore secondToFirst = scoreStrategy.score(secondParticipant, firstParticipant);
        BigDecimal finalScore = firstToSecond.total().add(secondToFirst.total())
                .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
        return new MatchingResult(campaign, firstProfile.getUser(), secondProfile.getUser(),
                firstToSecond, secondToFirst, finalScore);
    }

    private MatchingParticipant participant(UUID userId, UUID campaignId) {
        QuestionnaireSubmission submission = submissionRepository
                .findByTargetUser_UserIdAndCampaign_CampaignIdAndSourceAndStatus(
                        userId, campaignId, ResponseSource.SELF, ResponseStatus.SUBMITTED)
                .orElseThrow(() -> new InvalidMatchingException("Both users must submit the questionnaire"));
        return participant(submission);
    }

    private MatchingParticipant participant(QuestionnaireSubmission submission) {
        Map<UUID, MatchingAnswer> answers = new HashMap<>();
        for (QuestionnaireAnswer answer : submission.getAnswers()) {
            try {
                answers.put(answer.getQuestion().getQuestionId(), new MatchingAnswer(
                        answer.getQuestion().getCategory(), objectMapper.readTree(answer.getAnswerValue())));
            } catch (Exception exception) {
                throw new InvalidMatchingException("A questionnaire answer cannot be read");
            }
        }
        return new MatchingParticipant(submission.getTargetUser().getUserId(), answers);
    }

    private String pairKey(UUID firstUserId, UUID secondUserId) {
        return firstUserId.compareTo(secondUserId) < 0
                ? firstUserId + ":" + secondUserId : secondUserId + ":" + firstUserId;
    }

    private void requireMatchingStatus(CampaignStatus status) {
        if (status != CampaignStatus.MATCHING) {
            throw new InvalidMatchingException("Campaign must be in MATCHING status");
        }
    }
}
