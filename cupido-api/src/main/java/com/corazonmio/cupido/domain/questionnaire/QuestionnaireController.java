package com.corazonmio.cupido.domain.questionnaire;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.corazonmio.cupido.domain.questionnaire.dto.response.QuestionResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/campaigns")
public class QuestionnaireController {
    private final QuestionnaireService questionnaireService;

    @GetMapping("/{campaignSlug}/questions")
    public List<QuestionResponse> getQuestions(@PathVariable String campaignSlug) {
        return questionnaireService.getPublicQuestions(campaignSlug);
    }
}
