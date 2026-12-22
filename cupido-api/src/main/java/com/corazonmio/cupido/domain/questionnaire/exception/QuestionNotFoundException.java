package com.corazonmio.cupido.domain.questionnaire.exception;

import java.util.UUID;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class QuestionNotFoundException extends AppException {
    public QuestionNotFoundException(UUID questionId) {
        super(HttpStatus.NOT_FOUND, "Question not found: " + questionId);
    }
}
