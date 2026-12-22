package com.corazonmio.cupido.domain.matching.interaction.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class TwinInteractionException extends AppException {
    public TwinInteractionException(HttpStatus status, String message) {
        super(status, message);
    }
}
