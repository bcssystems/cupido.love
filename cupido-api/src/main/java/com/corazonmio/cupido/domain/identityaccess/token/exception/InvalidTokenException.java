package com.corazonmio.cupido.domain.identityaccess.token.exception;

import org.springframework.http.HttpStatus;
import com.corazonmio.cupido.shared.exception.AppException;

public class InvalidTokenException extends AppException {
    public InvalidTokenException() {
        super(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
    }
}