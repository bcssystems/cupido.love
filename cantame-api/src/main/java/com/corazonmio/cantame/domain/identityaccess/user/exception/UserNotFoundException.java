package com.corazonmio.cantame.domain.identityaccess.user.exception;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import com.corazonmio.cantame.shared.exception.AppException;

public class UserNotFoundException extends AppException {
    public UserNotFoundException(UUID id) {
        super(HttpStatus.NOT_FOUND, "User with id " + id + " not found");
    }
}
