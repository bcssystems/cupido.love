package com.corazonmio.cupido.domain.profile.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class InvalidProfileException extends AppException {
    public InvalidProfileException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
