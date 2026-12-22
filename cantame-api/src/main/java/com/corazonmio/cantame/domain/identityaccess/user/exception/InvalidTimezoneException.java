package com.corazonmio.cantame.domain.identityaccess.user.exception;

import org.springframework.http.HttpStatus;
import com.corazonmio.cantame.shared.exception.AppException;

public class InvalidTimezoneException extends AppException {
    public InvalidTimezoneException(String timezone) {
        super(HttpStatus.BAD_REQUEST, "Invalid timezone: " + timezone);
    }
}
