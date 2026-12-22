package com.corazonmio.cupido.domain.questionnaire.place.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class InvalidPlaceIdException extends AppException {
    public InvalidPlaceIdException() {
        super(HttpStatus.BAD_REQUEST, "Invalid Google Place ID");
    }
}
