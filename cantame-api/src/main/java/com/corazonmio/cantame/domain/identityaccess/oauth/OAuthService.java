package com.corazonmio.cantame.domain.identityaccess.oauth;

import java.util.Optional;

import com.corazonmio.cantame.domain.identityaccess.oauth.enums.OAuthProvider;
import com.corazonmio.cantame.domain.identityaccess.oauth.record.RegisterOAuthUserCommand;
import com.corazonmio.cantame.domain.identityaccess.user.entity.User;

public interface OAuthService {
    Optional<User> findUserByIdentityOrNull(OAuthProvider provider, String subject);
    User registerUser(RegisterOAuthUserCommand command);
}
