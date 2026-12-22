package com.corazonmio.cupido.domain.matching;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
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
import com.corazonmio.cupido.infrastructure.config.MatchingProperties;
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
    private final MatchingProperties matchingProperties;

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
        Map<String, List<UUID>> answerIndex = buildAnswerIndex(participants);
        Map<com.corazonmio.cupido.domain.profile.enums.GenderIdentity, List<UUID>> genderIndex =
                buildGenderIndex(participantIds, profiles);
        List<MatchingResult> newResults = new java.util.ArrayList<>();
        int calculated = 0;
        for (UUID firstId : participantIds) {
            UserProfile firstProfile = profiles.get(firstId);
            if (firstProfile == null) continue;
            Set<UUID> candidates = findCandidates(firstId, firstProfile, participants.get(firstId),
                    profiles, answerIndex, genderIndex, referenceDate);
            for (UUID secondId : candidates) {
                if (existingPairs.contains(pairKey(firstId, secondId))) continue;
                UserProfile secondProfile = profiles.get(secondId);
                if (secondProfile == null) continue;
                var eligibility = eligibilityService.evaluate(firstProfile, secondProfile, referenceDate);
                if (!eligibility.eligible()) continue;
                UUID canonicalFirst = firstId.compareTo(secondId) < 0 ? firstId : secondId;
                UUID canonicalSecond = firstId.compareTo(secondId) < 0 ? secondId : firstId;
                if (!existingPairs.add(pairKey(canonicalFirst, canonicalSecond))) continue;
                MatchingParticipant firstParticipant = participants.get(canonicalFirst);
                MatchingParticipant secondParticipant = participants.get(canonicalSecond);
                newResults.add(buildResult(campaign,
                        profiles.get(canonicalFirst), profiles.get(canonicalSecond),
                        firstParticipant, secondParticipant));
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

    private Set<UUID> findCandidates(UUID firstId, UserProfile firstProfile,
            MatchingParticipant firstParticipant, Map<UUID, UserProfile> profiles,
            Map<String, List<UUID>> answerIndex,
            Map<com.corazonmio.cupido.domain.profile.enums.GenderIdentity, List<UUID>> genderIndex,
            LocalDate referenceDate) {
        Set<UUID> candidates = new LinkedHashSet<>();
        int maxCandidates = matchingProperties.maxCandidatesPerUser();
        int maxInspected = maxCandidates * 10;
        int inspected = 0;

        for (Map.Entry<UUID, MatchingAnswer> answer : firstParticipant.answers().entrySet()) {
            List<UUID> indexed = answerIndex.get(answerKey(answer.getKey(), answer.getValue().value()));
            if (indexed == null) continue;
            for (UUID candidateId : indexed) {
                if (candidateId.equals(firstId)) continue;
                if (++inspected > maxInspected) break;
                if (isEligible(firstId, firstProfile, candidateId, profiles, referenceDate)) {
                    candidates.add(candidateId);
                }
                if (candidates.size() >= maxCandidates) return candidates;
            }
            if (inspected > maxInspected) break;
        }

        int fallbackLimit = maxCandidates * 20;
        inspected = 0;
        for (var preferredGender : firstProfile.getPreferredGenders()) {
            for (UUID candidateId : genderIndex.getOrDefault(preferredGender, List.of())) {
                if (candidateId.equals(firstId) || candidates.contains(candidateId)) continue;
                if (++inspected > fallbackLimit) return candidates;
                if (isEligible(firstId, firstProfile, candidateId, profiles, referenceDate)) {
                    candidates.add(candidateId);
                }
                if (candidates.size() >= maxCandidates) return candidates;
            }
        }
        return candidates;
    }

    private boolean isEligible(UUID firstId, UserProfile firstProfile, UUID candidateId,
            Map<UUID, UserProfile> profiles, LocalDate referenceDate) {
        UserProfile candidate = profiles.get(candidateId);
        return candidate != null && !candidate.getUser().getUserId().equals(firstId)
                && eligibilityService.evaluate(firstProfile, candidate, referenceDate).eligible();
    }

    private Map<String, List<UUID>> buildAnswerIndex(Map<UUID, MatchingParticipant> participants) {
        Map<String, List<UUID>> index = new HashMap<>();
        participants.forEach((userId, participant) -> participant.answers().forEach((questionId, answer) ->
                index.computeIfAbsent(answerKey(questionId, answer.value()), ignored -> new java.util.ArrayList<>())
                        .add(userId)));
        return index;
    }

    private Map<com.corazonmio.cupido.domain.profile.enums.GenderIdentity, List<UUID>> buildGenderIndex(
            List<UUID> participantIds, Map<UUID, UserProfile> profiles) {
        Map<com.corazonmio.cupido.domain.profile.enums.GenderIdentity, List<UUID>> index = new HashMap<>();
        for (UUID userId : participantIds) {
            UserProfile profile = profiles.get(userId);
            if (profile != null) index.computeIfAbsent(profile.getGenderIdentity(), ignored -> new java.util.ArrayList<>())
                    .add(userId);
        }
        return index;
    }

    private String answerKey(UUID questionId, com.fasterxml.jackson.databind.JsonNode value) {
        return questionId + ":" + value.toString();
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
