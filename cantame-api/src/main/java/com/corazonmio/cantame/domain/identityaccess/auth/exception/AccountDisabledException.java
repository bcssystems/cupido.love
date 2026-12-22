package com.corazonmio.cantame.domain.identityaccess.auth.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cantame.shared.exception.AppException;

public class AccountDisabledException extends AppException {
    public AccountDisabledException() {
        super(HttpStatus.FORBIDDEN, "Your account is disabled");
    }
}
