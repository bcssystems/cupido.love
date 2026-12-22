package com.corazonmio.cupido.domain.partner.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class InvalidPartnerPairException extends AppException {
    public InvalidPartnerPairException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
