package com.corazonmio.cupido.domain.profile.exception;

import java.util.UUID;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class UserProfileNotFoundException extends AppException {
    public UserProfileNotFoundException(UUID userId) {
        super(HttpStatus.NOT_FOUND, "Profile not found for user: " + userId);
    }
}
