package com.corazonmio.cupido.domain.identityaccess.user.exception;

import org.springframework.http.HttpStatus;
import com.corazonmio.cupido.shared.exception.AppException;

public class UserAlreadyExistsException extends AppException {
    public UserAlreadyExistsException() {
        super(HttpStatus.CONFLICT, "User already exists");
    }
}
