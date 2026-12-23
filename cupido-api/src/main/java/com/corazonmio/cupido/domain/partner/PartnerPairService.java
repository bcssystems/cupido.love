package com.corazonmio.cupido.domain.partner;

import java.util.List;
import java.util.UUID;

import com.corazonmio.cupido.domain.partner.dto.request.SubmitPartnerAnswersRequest;
import com.corazonmio.cupido.domain.partner.dto.response.PartnerPairResponse;
import com.corazonmio.cupido.domain.partner.dto.response.PartnerScoreResponse;
import com.corazonmio.cupido.domain.questionnaire.dto.response.QuestionResponse;

public interface PartnerPairService {
    PartnerPairResponse create(UUID userId);
    PartnerPairResponse join(UUID userId, String invitationCode);
    void close(UUID userId, UUID pairId);
    List<PartnerPairResponse> list(UUID userId);
    List<QuestionResponse> questions(UUID userId, UUID pairId);
    void submitAnswers(UUID userId, UUID pairId, SubmitPartnerAnswersRequest request);
    PartnerScoreResponse score(UUID userId, UUID pairId);
}
