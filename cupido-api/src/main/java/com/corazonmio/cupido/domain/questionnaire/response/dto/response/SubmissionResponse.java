package com.corazonmio.cupido.domain.questionnaire.response.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.corazonmio.cupido.domain.questionnaire.response.entity.QuestionnaireSubmission;
import com.corazonmio.cupido.domain.questionnaire.response.enums.ResponseSource;

public record SubmissionResponse(UUID submissionId, ResponseSource source, Instant submittedAt, int answerCount) {
    public static SubmissionResponse from(QuestionnaireSubmission submission) {
        return new SubmissionResponse(
                submission.getSubmissionId(),
                submission.getSource(),
                submission.getSubmittedAt(),
                submission.getAnswers().size());
    }
}
