package com.corazonmio.cupido.domain.questionnaire.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class InvalidQuestionException extends AppException {
    public InvalidQuestionException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
