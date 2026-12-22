package com.corazonmio.cupido.domain.notification;

import org.springframework.http.HttpStatus;

import com.corazonmio.cupido.shared.exception.AppException;

public class NotificationNotFoundException extends AppException {
    public NotificationNotFoundException() {
        super(HttpStatus.NOT_FOUND, "Notification not found");
    }
}
