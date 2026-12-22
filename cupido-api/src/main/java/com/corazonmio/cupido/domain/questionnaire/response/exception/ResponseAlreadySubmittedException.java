package com.corazonmio.cupido.domain.questionnaire.response.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class ResponseAlreadySubmittedException extends AppException {
    public ResponseAlreadySubmittedException() {
        super(HttpStatus.CONFLICT, "A response has already been submitted");
    }
}
