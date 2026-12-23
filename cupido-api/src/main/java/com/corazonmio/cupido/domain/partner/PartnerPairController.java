package com.corazonmio.cupido.domain.partner;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.corazonmio.cupido.domain.identityaccess.security.AuthContext;
import com.corazonmio.cupido.domain.partner.dto.request.SubmitPartnerAnswersRequest;
import com.corazonmio.cupido.domain.partner.dto.response.PartnerPairResponse;
import com.corazonmio.cupido.domain.partner.dto.response.PartnerScoreResponse;
import com.corazonmio.cupido.domain.questionnaire.dto.response.QuestionResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users/me/partner-pairs")
public class PartnerPairController {
    private final PartnerPairService pairService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PartnerPairResponse create(@AuthenticationPrincipal AuthContext auth) {
        return pairService.create(auth.userId());
    }

    @PostMapping("/join/{invitationCode}")
    public PartnerPairResponse join(@AuthenticationPrincipal AuthContext auth,
            @PathVariable String invitationCode) {
        return pairService.join(auth.userId(), invitationCode);
    }

    @GetMapping
    public List<PartnerPairResponse> list(@AuthenticationPrincipal AuthContext auth) {
        return pairService.list(auth.userId());
    }

    @DeleteMapping("/{pairId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void close(@AuthenticationPrincipal AuthContext auth, @PathVariable UUID pairId) {
        pairService.close(auth.userId(), pairId);
    }

    @GetMapping("/{pairId}/questions")
    public List<QuestionResponse> questions(@AuthenticationPrincipal AuthContext auth, @PathVariable UUID pairId) {
        return pairService.questions(auth.userId(), pairId);
    }

    @PostMapping("/{pairId}/answers")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void submitAnswers(@AuthenticationPrincipal AuthContext auth, @PathVariable UUID pairId,
            @Valid @RequestBody SubmitPartnerAnswersRequest request) {
        pairService.submitAnswers(auth.userId(), pairId, request);
    }

    @GetMapping("/{pairId}/score")
    public PartnerScoreResponse score(@AuthenticationPrincipal AuthContext auth, @PathVariable UUID pairId) {
        return pairService.score(auth.userId(), pairId);
    }
}
