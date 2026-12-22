package com.corazonmio.cupido.domain.invitation.exception;

import java.util.UUID;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class InvitationNotFoundException extends AppException {
    public InvitationNotFoundException() {
        super(HttpStatus.NOT_FOUND, "Invitation not found or no longer available");
    }

    public InvitationNotFoundException(UUID invitationId) {
        super(HttpStatus.NOT_FOUND, "Invitation not found: " + invitationId);
    }
}
