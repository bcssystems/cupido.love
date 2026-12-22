package com.corazonmio.cupido.domain.invitation.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class InvalidInvitationException extends AppException {
    public InvalidInvitationException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
