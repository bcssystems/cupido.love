package com.corazonmio.cupido.domain.questionnaire;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.corazonmio.cupido.domain.questionnaire.dto.request.AssignQuestionRequest;
import com.corazonmio.cupido.domain.questionnaire.dto.request.CreateQuestionRequest;
import com.corazonmio.cupido.domain.questionnaire.dto.response.QuestionResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminQuestionnaireController {
    private final QuestionnaireService questionnaireService;

    @PostMapping("/questions")
    public QuestionResponse create(@Valid @RequestBody CreateQuestionRequest request) {
        return questionnaireService.create(request);
    }

    @PostMapping("/campaigns/{campaignId}/questions/{questionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assign(@PathVariable UUID campaignId, @PathVariable UUID questionId,
            @Valid @RequestBody AssignQuestionRequest request) {
        questionnaireService.assignToCampaign(campaignId, questionId, request);
    }
}
