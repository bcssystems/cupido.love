package com.corazonmio.cupido.domain.profile.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class SensitiveDataConsentRequiredException extends AppException {
    public SensitiveDataConsentRequiredException() {
        super(HttpStatus.BAD_REQUEST, "Consent is required to save gender and sexual orientation");
    }
}
