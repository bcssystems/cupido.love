package com.corazonmio.cupido.domain.questionnaire.place.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class GooglePlaceLookupException extends AppException {
    public GooglePlaceLookupException() {
        super(HttpStatus.BAD_GATEWAY, "Google Places lookup failed");
    }
}
