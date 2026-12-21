package com.corazonmio.cantame.domain.user;

import java.util.Optional;
import java.util.UUID;

import com.corazonmio.cantame.domain.user.entity.User;
import com.corazonmio.cantame.domain.user.enums.OAuthProvider;
import com.corazonmio.cantame.domain.user.record.CreateUserCommand;

public interface UserService {
    Optional<User> findByIdentity(OAuthProvider provider, String subject);
    User create(CreateUserCommand command);
    User getById(UUID id);
}
