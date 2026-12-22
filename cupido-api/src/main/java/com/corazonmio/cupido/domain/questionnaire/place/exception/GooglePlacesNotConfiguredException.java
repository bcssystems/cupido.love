package com.corazonmio.cupido.domain.questionnaire.place.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class GooglePlacesNotConfiguredException extends AppException {
    public GooglePlacesNotConfiguredException() {
        super(HttpStatus.SERVICE_UNAVAILABLE, "Google Places is not configured");
    }
}
