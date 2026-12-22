package com.corazonmio.cupido.domain.partner.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class PartnerPairNotFoundException extends AppException {
    public PartnerPairNotFoundException() {
        super(HttpStatus.NOT_FOUND, "Partner pair not found");
    }
}
