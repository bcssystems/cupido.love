package com.corazonmio.cupido.domain.questionnaire.response.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class InvalidAnswerException extends AppException {
    public InvalidAnswerException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
