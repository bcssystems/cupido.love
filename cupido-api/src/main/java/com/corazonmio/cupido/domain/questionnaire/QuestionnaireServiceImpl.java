package com.corazonmio.cupido.domain.questionnaire;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corazonmio.cupido.domain.event.campaign.CampaignRepository;
import com.corazonmio.cupido.domain.event.campaign.enums.CampaignStatus;
import com.corazonmio.cupido.domain.event.campaign.exception.CampaignNotFoundException;
import com.corazonmio.cupido.domain.questionnaire.dto.request.AssignQuestionRequest;
import com.corazonmio.cupido.domain.questionnaire.dto.request.CreateQuestionRequest;
import com.corazonmio.cupido.domain.questionnaire.dto.request.QuestionOptionRequest;
import com.corazonmio.cupido.domain.questionnaire.dto.response.QuestionResponse;
import com.corazonmio.cupido.domain.questionnaire.dto.response.CampaignQuestionResponse;
import com.corazonmio.cupido.domain.questionnaire.dto.request.UpdateQuestionRequest;
import com.corazonmio.cupido.domain.questionnaire.entity.CampaignQuestion;
import com.corazonmio.cupido.domain.questionnaire.entity.Question;
import com.corazonmio.cupido.domain.questionnaire.enums.QuestionType;
import com.corazonmio.cupido.domain.questionnaire.exception.InvalidQuestionException;
import com.corazonmio.cupido.domain.questionnaire.exception.QuestionAlreadyAssignedException;
import com.corazonmio.cupido.domain.questionnaire.exception.QuestionNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class QuestionnaireServiceImpl implements QuestionnaireService {
    private final QuestionRepository questionRepository;
    private final CampaignQuestionRepository campaignQuestionRepository;
    private final CampaignRepository campaignRepository;

    @Override
    @Transactional
    public QuestionResponse create(CreateQuestionRequest request) {
        validateQuestion(request);
        String code = request.code().trim().toLowerCase(Locale.ROOT);
        if (questionRepository.existsByCode(code)) {
            throw new InvalidQuestionException("Question code already exists: " + code);
        }

        Question question = new Question(code, request.prompt().trim(), request.type(), request.category());
        List<QuestionOptionRequest> options = request.options() == null ? List.of() : request.options();
        for (QuestionOptionRequest option : options) {
            question.addOption(
                    option.key().trim().toLowerCase(Locale.ROOT),
                    option.label().trim(),
                    option.sortOrder());
        }
        return QuestionResponse.from(questionRepository.save(question), false);
    }

    @Override
    @Transactional
    public void assignToCampaign(UUID campaignId, UUID questionId, AssignQuestionRequest request) {
        var campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new CampaignNotFoundException(campaignId));
        Question question = questionRepository.findByQuestionIdAndActiveTrue(questionId)
                .orElseThrow(() -> new QuestionNotFoundException(questionId));

        if (campaign.getStatus() != CampaignStatus.DRAFT) {
            throw new InvalidQuestionException("Questions can only be assigned to draft campaigns");
        }
        if (campaignQuestionRepository.existsByCampaign_CampaignIdAndQuestion_QuestionId(campaignId, questionId)) {
            throw new QuestionAlreadyAssignedException();
        }
        if (campaignQuestionRepository.existsByCampaign_CampaignIdAndDisplayOrder(campaignId, request.displayOrder())) {
            throw new InvalidQuestionException("Question display order is already in use");
        }

        campaignQuestionRepository.save(new CampaignQuestion(
                campaign, question, request.displayOrder(), request.required()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponse> getAllActiveQuestions() {
        return questionRepository.findByActiveTrueOrderByCodeAsc().stream()
                .map(question -> QuestionResponse.from(question, false)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CampaignQuestionResponse> getCampaignQuestions(UUID campaignId) {
        if (!campaignRepository.existsById(campaignId)) {
            throw new CampaignNotFoundException(campaignId);
        }
        return campaignQuestionRepository.findByCampaign_CampaignIdOrderByDisplayOrderAsc(campaignId).stream()
                .map(CampaignQuestionResponse::from).toList();
    }

    @Override
    @Transactional
    public QuestionResponse update(UUID questionId, UpdateQuestionRequest request) {
        validateQuestion(request.type(), request.options());
        Question question = questionRepository.findByQuestionIdAndActiveTrue(questionId)
                .orElseThrow(() -> new QuestionNotFoundException(questionId));
        question.replaceContent(request.prompt().trim(), request.type(), request.category(),
                request.options() == null ? List.of() : request.options());
        return QuestionResponse.from(question, false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponse> getPublicQuestions(String campaignSlug) {
        var campaign = campaignRepository.findBySlug(campaignSlug.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new CampaignNotFoundException(campaignSlug));
        if (campaign.getStatus() == CampaignStatus.DRAFT || campaign.getStatus() == CampaignStatus.ARCHIVED) {
            throw new CampaignNotFoundException(campaignSlug);
        }
        return campaignQuestionRepository.findByCampaign_CampaignIdOrderByDisplayOrderAsc(campaign.getCampaignId())
                .stream()
                .map(item -> QuestionResponse.from(item.getQuestion(), item.isRequired()))
                .toList();
    }

    private void validateQuestion(CreateQuestionRequest request) {
        if (request.code() == null || !request.code().trim().matches("[a-zA-Z0-9]+(?:_[a-zA-Z0-9]+)*")) {
            throw new InvalidQuestionException("Question code must contain only letters, numbers and underscores");
        }
        validateQuestion(request.type(), request.options());
    }

    private void validateQuestion(QuestionType type, List<QuestionOptionRequest> requestOptions) {
        List<QuestionOptionRequest> options = requestOptions == null ? List.of() : requestOptions;
        boolean choice = type == QuestionType.SINGLE_CHOICE || type == QuestionType.MULTIPLE_CHOICE;
        if (choice && options.size() < 2) {
            throw new InvalidQuestionException("Choice questions require at least two options");
        }
        if (!choice && !options.isEmpty()) {
            throw new InvalidQuestionException("Only choice questions can have options");
        }
        Set<String> keys = new HashSet<>();
        for (QuestionOptionRequest option : options) {
            String key = option.key().trim().toLowerCase(Locale.ROOT);
            if (!keys.add(key)) {
                throw new InvalidQuestionException("Question option keys must be unique");
            }
        }
    }
}
