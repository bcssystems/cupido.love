package com.corazonmio.cantame.domain.token.exception;

import org.springframework.http.HttpStatus;
import com.corazonmio.cantame.shared.exception.AppException;

public class InvalidTokenException extends AppException {
    public InvalidTokenException() {
        super(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
    }
}