package com.corazonmio.cupido.domain.questionnaire.response;

import java.time.Instant;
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
import com.corazonmio.cupido.domain.identityaccess.token.TokenService;
import com.corazonmio.cupido.domain.identityaccess.user.UserService;
import com.corazonmio.cupido.domain.invitation.InvitationRepository;
import com.corazonmio.cupido.domain.invitation.entity.Invitation;
import com.corazonmio.cupido.domain.invitation.exception.InvitationNotFoundException;
import com.corazonmio.cupido.domain.questionnaire.CampaignQuestionRepository;
import com.corazonmio.cupido.domain.questionnaire.entity.CampaignQuestion;
import com.corazonmio.cupido.domain.questionnaire.entity.Question;
import com.corazonmio.cupido.domain.questionnaire.enums.QuestionType;
import com.corazonmio.cupido.domain.questionnaire.place.GooglePlacesService;
import com.corazonmio.cupido.domain.questionnaire.place.dto.PlaceResponse;
import com.corazonmio.cupido.domain.questionnaire.response.dto.request.AnswerRequest;
import com.corazonmio.cupido.domain.questionnaire.response.dto.request.SubmitQuestionnaireRequest;
import com.corazonmio.cupido.domain.questionnaire.response.entity.QuestionnaireAnswer;
import com.corazonmio.cupido.domain.questionnaire.response.entity.QuestionnaireSubmission;
import com.corazonmio.cupido.domain.questionnaire.response.enums.ResponseSource;
import com.corazonmio.cupido.domain.questionnaire.response.exception.InvalidAnswerException;
import com.corazonmio.cupido.domain.questionnaire.response.exception.ResponseAlreadySubmittedException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class QuestionnaireResponseServiceImpl implements QuestionnaireResponseService {
    private final QuestionnaireSubmissionRepository submissionRepository;
    private final CampaignRepository campaignRepository;
    private final CampaignQuestionRepository campaignQuestionRepository;
    private final InvitationRepository invitationRepository;
    private final UserService userService;
    private final TokenService tokenService;
    private final GooglePlacesService googlePlacesService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public QuestionnaireSubmission submitFromInvitation(String rawToken, SubmitQuestionnaireRequest request) {
        Invitation invitation = findInvitation(rawToken);
        Instant now = Instant.now();
        if (!invitation.isAvailable(now) || invitation.getCampaign().getStatus() != CampaignStatus.OPEN) {
            throw new InvitationNotFoundException();
        }

        QuestionnaireSubmission submission = buildSubmission(
                invitation.getOwner(), invitation.getCampaign(), invitation, null,
                ResponseSource.FRIEND, request);
        if (invitationRepository.incrementResponseCountIfAvailable(invitation.getInvitationId(), now) != 1) {
            throw new InvitationNotFoundException();
        }
        return submissionRepository.save(submission);
    }

    @Override
    @Transactional
    public QuestionnaireSubmission submitSelf(UUID userId, UUID campaignId, SubmitQuestionnaireRequest request) {
        var campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new CampaignNotFoundException(campaignId));
        if (campaign.getStatus() != CampaignStatus.OPEN) {
            throw new InvalidAnswerException("Questionnaire responses are only accepted for open campaigns");
        }
        if (submissionRepository.existsByTargetUser_UserIdAndCampaign_CampaignIdAndSource(
                userId, campaignId, ResponseSource.SELF)) {
            throw new ResponseAlreadySubmittedException();
        }
        var user = userService.getUserByIdOrThrow(userId);
        return submissionRepository.save(buildSubmission(
                user, campaign, null, user, ResponseSource.SELF, request));
    }

    private QuestionnaireSubmission buildSubmission(com.corazonmio.cupido.domain.identityaccess.user.entity.User target,
            com.corazonmio.cupido.domain.event.campaign.entity.Campaign campaign,
            Invitation invitation,
            com.corazonmio.cupido.domain.identityaccess.user.entity.User respondent,
            ResponseSource source,
            SubmitQuestionnaireRequest request) {
        List<CampaignQuestion> assigned = campaignQuestionRepository
                .findByCampaign_CampaignIdOrderByDisplayOrderAsc(campaign.getCampaignId());
        Map<UUID, CampaignQuestion> questions = new HashMap<>();
        for (CampaignQuestion item : assigned) questions.put(item.getQuestion().getQuestionId(), item);
        Map<UUID, JsonNode> answers = validateAnswers(request.answers(), questions);

        QuestionnaireSubmission submission = new QuestionnaireSubmission(target, campaign, invitation, respondent, source);
        for (CampaignQuestion item : assigned) {
            JsonNode answer = answers.get(item.getQuestion().getQuestionId());
            if (answer != null) {
                submission.addAnswer(new QuestionnaireAnswer(submission, item.getQuestion(), answer.toString()));
            }
        }
        return submission;
    }

    private Map<UUID, JsonNode> validateAnswers(List<AnswerRequest> requests,
            Map<UUID, CampaignQuestion> questions) {
        Map<UUID, JsonNode> answers = new HashMap<>();
        for (AnswerRequest request : requests) {
            CampaignQuestion assignment = questions.get(request.questionId());
            if (assignment == null) throw new InvalidAnswerException("Question is not part of this campaign");
            if (answers.containsKey(request.questionId())) {
                throw new InvalidAnswerException("Question cannot be answered more than once");
            }
            answers.put(request.questionId(), normalizeAnswer(assignment.getQuestion(), request.value()));
        }
        for (CampaignQuestion assignment : questions.values()) {
            if (assignment.isRequired() && !answers.containsKey(assignment.getQuestion().getQuestionId())) {
                throw new InvalidAnswerException("All required questions must be answered");
            }
        }
        return answers;
    }

    private JsonNode normalizeAnswer(Question question, JsonNode value) {
        if (value == null || value.isNull()) throw new InvalidAnswerException("Answer value is required");
        return switch (question.getType()) {
            case SINGLE_CHOICE -> normalizeSingleChoice(question, value);
            case MULTIPLE_CHOICE -> normalizeMultipleChoice(question, value);
            case SCALE -> normalizeScale(value);
            case SHORT_TEXT -> normalizeShortText(value);
            case PLACE -> normalizePlace(value);
        };
    }

    private JsonNode normalizeSingleChoice(Question question, JsonNode value) {
        if (!value.isTextual() || question.getOptions().stream().noneMatch(o -> o.getKey().equals(value.textValue()))) {
            throw new InvalidAnswerException("Invalid single choice answer");
        }
        return value;
    }

    private JsonNode normalizeMultipleChoice(Question question, JsonNode value) {
        if (!value.isArray() || value.isEmpty()) throw new InvalidAnswerException("Invalid multiple choice answer");
        Set<String> valid = question.getOptions().stream().map(o -> o.getKey()).collect(java.util.stream.Collectors.toSet());
        Set<String> selected = new HashSet<>();
        for (JsonNode item : value) {
            if (!item.isTextual() || !valid.contains(item.textValue()) || !selected.add(item.textValue())) {
                throw new InvalidAnswerException("Invalid multiple choice answer");
            }
        }
        return value;
    }

    private JsonNode normalizeScale(JsonNode value) {
        if (!value.isIntegralNumber() || value.intValue() < 1 || value.intValue() > 5) {
            throw new InvalidAnswerException("Scale answers must be between 1 and 5");
        }
        return value;
    }

    private JsonNode normalizeShortText(JsonNode value) {
        if (!value.isTextual() || value.textValue().isBlank() || value.textValue().length() > 500) {
            throw new InvalidAnswerException("Text answers must contain between 1 and 500 characters");
        }
        return objectMapper.getNodeFactory().textNode(value.textValue().trim());
    }

    private JsonNode normalizePlace(JsonNode value) {
        JsonNode placeId = value.get("placeId");
        if (!value.isObject() || placeId == null || !placeId.isTextual()) {
            throw new InvalidAnswerException("A placeId is required for place answers");
        }
        PlaceResponse place = googlePlacesService.getPlace(placeId.textValue());
        ObjectNode normalized = objectMapper.createObjectNode();
        normalized.put("placeId", place.placeId());
        normalized.put("name", place.name());
        normalized.put("address", place.address());
        normalized.put("latitude", place.latitude());
        normalized.put("longitude", place.longitude());
        return normalized;
    }

    private Invitation findInvitation(String rawToken) {
        if (rawToken == null || rawToken.length() < 32 || rawToken.length() > 200) {
            throw new InvitationNotFoundException();
        }
        return invitationRepository.findByTokenHash(tokenService.hashToken(rawToken))
                .orElseThrow(InvitationNotFoundException::new);
    }
}
