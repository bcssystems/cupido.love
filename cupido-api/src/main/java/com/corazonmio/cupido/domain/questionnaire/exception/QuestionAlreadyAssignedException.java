package com.corazonmio.cupido.domain.questionnaire.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class QuestionAlreadyAssignedException extends AppException {
    public QuestionAlreadyAssignedException() {
        super(HttpStatus.CONFLICT, "Question is already assigned to this campaign");
    }
}
