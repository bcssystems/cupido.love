package com.corazonmio.cantame.domain.identityaccess.user.exception;

import org.springframework.http.HttpStatus;
import com.corazonmio.cantame.shared.exception.AppException;

public class UserAlreadyExistsException extends AppException {
    public UserAlreadyExistsException() {
        super(HttpStatus.CONFLICT, "User already exists");
    }
}
