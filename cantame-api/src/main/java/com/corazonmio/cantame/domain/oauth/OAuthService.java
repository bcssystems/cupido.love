package com.corazonmio.cantame.domain.oauth;

import java.util.Optional;

import com.corazonmio.cantame.domain.oauth.enums.OAuthProvider;
import com.corazonmio.cantame.domain.oauth.record.RegisterOAuthUserCommand;
import com.corazonmio.cantame.domain.user.entity.User;

public interface OAuthService {
    Optional<User> findUserByIdentityOrNull(OAuthProvider provider, String subject);
    User registerUser(RegisterOAuthUserCommand command);
}
