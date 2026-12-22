package com.corazonmio.cupido.domain.identityaccess.oauth;

import java.util.Optional;

import com.corazonmio.cupido.domain.identityaccess.oauth.enums.OAuthProvider;
import com.corazonmio.cupido.domain.identityaccess.oauth.record.RegisterOAuthUserCommand;
import com.corazonmio.cupido.domain.identityaccess.user.entity.User;

public interface OAuthService {
    Optional<User> findUserByIdentityOrNull(OAuthProvider provider, String subject);
    User registerUser(RegisterOAuthUserCommand command);
}
