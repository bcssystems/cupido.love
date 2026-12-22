package com.corazonmio.cupido.domain.identityaccess.auth.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class AccountDisabledException extends AppException {
    public AccountDisabledException() {
        super(HttpStatus.FORBIDDEN, "Your account is disabled");
    }
}
