package com.corazonmio.cupido.domain.event.campaign.exception;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class InvalidCampaignTransitionException extends AppException {
    public InvalidCampaignTransitionException(String from, String to) {
        super(HttpStatus.CONFLICT, "Invalid campaign transition from " + from + " to " + to);
    }
}
