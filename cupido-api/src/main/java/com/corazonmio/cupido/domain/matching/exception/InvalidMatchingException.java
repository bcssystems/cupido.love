package com.corazonmio.cupido.domain.matching.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class InvalidMatchingException extends AppException {
    public InvalidMatchingException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
