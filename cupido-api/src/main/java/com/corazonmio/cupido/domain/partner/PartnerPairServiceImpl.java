package com.corazonmio.cupido.domain.partner;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corazonmio.cupido.domain.identityaccess.token.TokenService;
import com.corazonmio.cupido.domain.identityaccess.user.UserService;
import com.corazonmio.cupido.domain.audit.AuditService;
import com.corazonmio.cupido.domain.audit.enums.AuditAction;
import com.corazonmio.cupido.domain.partner.dto.request.PartnerAnswerRequest;
import com.corazonmio.cupido.domain.partner.dto.request.SubmitPartnerAnswersRequest;
import com.corazonmio.cupido.domain.partner.dto.response.PartnerPairResponse;
import com.corazonmio.cupido.domain.partner.dto.response.PartnerScoreResponse;
import com.corazonmio.cupido.domain.partner.entity.PartnerAnswer;
import com.corazonmio.cupido.domain.partner.entity.PartnerPair;
import com.corazonmio.cupido.domain.partner.enums.PartnerPairStatus;
import com.corazonmio.cupido.domain.partner.exception.InvalidPartnerPairException;
import com.corazonmio.cupido.domain.partner.exception.PartnerPairNotFoundException;
import com.corazonmio.cupido.domain.questionnaire.QuestionRepository;
import com.corazonmio.cupido.domain.questionnaire.dto.response.QuestionResponse;
import com.corazonmio.cupido.domain.questionnaire.entity.Question;
import com.corazonmio.cupido.domain.questionnaire.enums.QuestionType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PartnerPairServiceImpl implements PartnerPairService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int CODE_BYTES = 24;

    private final PartnerPairRepository pairRepository;
    private final PartnerAnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final UserService userService;
    private final TokenService tokenService;
    private final ObjectMapper objectMapper;
    private final AuditService auditService;

    @Override
    @Transactional
    public PartnerPairResponse create(UUID userId) {
        String code = generateCode();
        PartnerPair pair = pairRepository.save(new PartnerPair(
                userService.getUserByIdOrThrow(userId),
                tokenService.hashToken(code),
                Instant.now().plus(30, ChronoUnit.DAYS)));
        return PartnerPairResponse.from(pair, code);
    }

    @Override
    @Transactional
    public PartnerPairResponse join(UUID userId, String invitationCode) {
        if (invitationCode == null || invitationCode.length() < 24 || invitationCode.length() > 100) {
            throw new PartnerPairNotFoundException();
        }
        PartnerPair pair = pairRepository.findByCodeHash(tokenService.hashToken(invitationCode))
                .orElseThrow(PartnerPairNotFoundException::new);
        if (!pair.canJoin(Instant.now()) || pair.getOwner().getUserId().equals(userId)) {
            throw new InvalidPartnerPairException("This partner code cannot be used");
        }
        pair.link(userService.getUserByIdOrThrow(userId), Instant.now());
        auditService.record(userId, AuditAction.PARTNER_PAIR_JOINED, "PARTNER_PAIR", pair.getPairId());
        return PartnerPairResponse.withoutCode(pair);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PartnerPairResponse> list(UUID userId) {
        return pairRepository.findByOwner_UserIdOrPartner_UserIdOrderByCreatedAtDesc(userId, userId)
                .stream().map(PartnerPairResponse::withoutCode).toList();
    }

    @Override
    @Transactional
    public void close(UUID userId, UUID pairId) {
        PartnerPair pair = pairRepository.findById(pairId).orElseThrow(PartnerPairNotFoundException::new);
        if (!pair.getOwner().getUserId().equals(userId)
                && (pair.getPartner() == null || !pair.getPartner().getUserId().equals(userId))) {
            throw new PartnerPairNotFoundException();
        }
        pair.close();
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponse> questions(UUID userId, UUID pairId) {
        requireActiveMember(userId, pairId);
        return questionRepository.findByActiveTrueOrderByCodeAsc().stream()
                .map(question -> QuestionResponse.from(question, false)).toList();
    }

    @Override
    @Transactional
    public void submitAnswers(UUID userId, UUID pairId, SubmitPartnerAnswersRequest request) {
        PartnerPair pair = requireActiveMember(userId, pairId);
        UUID otherUserId = counterpartId(pair, userId);
        if (!request.subjectUserId().equals(userId) && !request.subjectUserId().equals(otherUserId)) {
            throw new InvalidPartnerPairException("Subject must be one of the pair members");
        }
        Set<UUID> submitted = new HashSet<>();
        for (PartnerAnswerRequest requestAnswer : request.answers()) {
            if (!submitted.add(requestAnswer.questionId())) {
                throw new InvalidPartnerPairException("A question cannot be answered more than once");
            }
            Question question = questionRepository.findByQuestionIdAndActiveTrue(requestAnswer.questionId())
                    .orElseThrow(() -> new InvalidPartnerPairException("Question is not available"));
            JsonNode normalized = validateAnswer(question, requestAnswer.value());
            var existing = answerRepository
                    .findByPair_PairIdAndRespondent_UserIdAndSubject_UserIdAndQuestion_QuestionId(
                            pairId, userId, request.subjectUserId(), question.getQuestionId());
            if (existing.isPresent()) existing.get().updateValue(normalized.toString());
            else answerRepository.save(new PartnerAnswer(
                    pair, userService.getUserByIdOrThrow(userId),
                    userService.getUserByIdOrThrow(request.subjectUserId()), question, normalized.toString()));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PartnerScoreResponse score(UUID userId, UUID pairId) {
        PartnerPair pair = requireActiveMember(userId, pairId);
        UUID firstId = pair.getOwner().getUserId();
        UUID secondId = pair.getPartner().getUserId();
        Map<String, JsonNode> answers = new HashMap<>();
        for (PartnerAnswer answer : answerRepository.findByPair_PairId(pairId)) {
            try {
                answers.put(key(answer.getRespondent().getUserId(), answer.getSubject().getUserId(),
                        answer.getQuestion().getQuestionId()), objectMapper.readTree(answer.getAnswerValue()));
            } catch (Exception exception) {
                throw new InvalidPartnerPairException("A partner answer cannot be read");
            }
        }
        Score firstScore = calculateScore(firstId, secondId, answers);
        Score secondScore = calculateScore(secondId, firstId, answers);
        UUID winner = firstScore.score().compareTo(secondScore.score()) > 0 ? firstId
                : secondScore.score().compareTo(firstScore.score()) > 0 ? secondId : null;
        return new PartnerScoreResponse(pairId, firstId, pair.getOwner().getDisplayName(), firstScore.score(),
                secondId, pair.getPartner().getDisplayName(), secondScore.score(), winner,
                firstScore.compared() + secondScore.compared());
    }

    private Score calculateScore(UUID guesser, UUID subject, Map<String, JsonNode> answers) {
        int compared = 0;
        int correct = 0;
        String prefix = key(guesser, subject, null);
        for (Map.Entry<String, JsonNode> entry : answers.entrySet()) {
            if (!entry.getKey().startsWith(prefix)) continue;
            UUID questionId = UUID.fromString(entry.getKey().substring(prefix.length()));
            JsonNode ownAnswer = answers.get(key(subject, subject, questionId));
            if (ownAnswer == null) continue;
            compared++;
            if (sameAnswer(entry.getValue(), ownAnswer)) correct++;
        }
        BigDecimal score = compared == 0 ? BigDecimal.ZERO.setScale(2)
                : BigDecimal.valueOf(correct * 100L).divide(BigDecimal.valueOf(compared), 2, RoundingMode.HALF_UP);
        return new Score(score, compared);
    }

    private JsonNode validateAnswer(Question question, JsonNode value) {
        if (value == null || value.isNull()) throw new InvalidPartnerPairException("Answer value is required");
        return switch (question.getType()) {
            case SINGLE_CHOICE -> {
                if (!value.isTextual() || question.getOptions().stream().noneMatch(o -> o.getKey().equals(value.textValue())))
                    throw new InvalidPartnerPairException("Invalid single choice answer");
                yield value;
            }
            case MULTIPLE_CHOICE -> {
                if (!value.isArray() || value.isEmpty()) throw new InvalidPartnerPairException("Invalid multiple choice answer");
                yield value;
            }
            case SCALE -> {
                if (!value.isIntegralNumber() || value.intValue() < 1 || value.intValue() > 5)
                    throw new InvalidPartnerPairException("Scale answers must be between 1 and 5");
                yield value;
            }
            case SHORT_TEXT -> {
                if (!value.isTextual() || value.textValue().isBlank() || value.textValue().length() > 500)
                    throw new InvalidPartnerPairException("Text answers must contain between 1 and 500 characters");
                yield objectMapper.getNodeFactory().textNode(value.textValue().trim());
            }
            case PLACE -> {
                if (!value.isObject() || value.get("placeId") == null || !value.get("placeId").isTextual())
                    throw new InvalidPartnerPairException("A placeId is required for place answers");
                yield value;
            }
        };
    }

    private boolean sameAnswer(JsonNode first, JsonNode second) {
        return first.isNumber() && second.isNumber()
                ? first.decimalValue().compareTo(second.decimalValue()) == 0
                : first.equals(second);
    }

    private PartnerPair requireActiveMember(UUID userId, UUID pairId) {
        PartnerPair pair = pairRepository.findById(pairId).orElseThrow(PartnerPairNotFoundException::new);
        if (pair.getStatus() != PartnerPairStatus.ACTIVE || pair.getPartner() == null
                || (!pair.getOwner().getUserId().equals(userId) && !pair.getPartner().getUserId().equals(userId))) {
            throw new PartnerPairNotFoundException();
        }
        return pair;
    }

    private UUID counterpartId(PartnerPair pair, UUID userId) {
        return pair.getOwner().getUserId().equals(userId)
                ? pair.getPartner().getUserId() : pair.getOwner().getUserId();
    }

    private String key(UUID respondent, UUID subject, UUID question) {
        return respondent + ":" + subject + ":" + (question == null ? "" : question);
    }

    private String generateCode() {
        byte[] bytes = new byte[CODE_BYTES];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private record Score(BigDecimal score, int compared) { }
}
