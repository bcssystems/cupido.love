package com.corazonmio.cupido.domain.profile.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class UnderageUserException extends AppException {
    public UnderageUserException() {
        super(HttpStatus.FORBIDDEN, "Cupido is only available to users aged 18 or older");
    }
}
