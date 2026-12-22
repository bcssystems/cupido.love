package com.corazonmio.cupido.domain.questionnaire.response;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.corazonmio.cupido.domain.identityaccess.security.AuthContext;
import com.corazonmio.cupido.domain.questionnaire.response.dto.request.SubmitQuestionnaireRequest;
import com.corazonmio.cupido.domain.questionnaire.response.dto.response.SubmissionResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class QuestionnaireResponseController {
    private final QuestionnaireResponseService responseService;

    @PostMapping("/api/v1/invitations/{token}/responses")
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionResponse submitFromInvitation(@PathVariable String token,
            @Valid @RequestBody SubmitQuestionnaireRequest request) {
        return SubmissionResponse.from(responseService.submitFromInvitation(token, request));
    }

    @PostMapping("/api/v1/users/me/campaigns/{campaignId}/responses")
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionResponse submitSelf(@AuthenticationPrincipal AuthContext auth,
            @PathVariable UUID campaignId,
            @Valid @RequestBody SubmitQuestionnaireRequest request) {
        return SubmissionResponse.from(responseService.submitSelf(auth.userId(), campaignId, request));
    }
}
