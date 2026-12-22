package com.corazonmio.cantame.domain.identityaccess.user;

import java.util.Optional;
import java.util.UUID;

import com.corazonmio.cantame.domain.identityaccess.user.entity.User;
import com.corazonmio.cantame.domain.identityaccess.user.record.CreateUserCommand;

public interface UserService {
    User createUser(CreateUserCommand command);
    Optional<User> getUserByIdOrNull(UUID id);
    User getUserByIdOrThrow(UUID id);
}
