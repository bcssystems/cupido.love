package com.corazonmio.cupido.domain.event.campaign.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class InvalidCampaignException extends AppException {
    public InvalidCampaignException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
