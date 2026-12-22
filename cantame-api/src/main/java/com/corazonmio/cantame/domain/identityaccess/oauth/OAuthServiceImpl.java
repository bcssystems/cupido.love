package com.corazonmio.cantame.domain.identityaccess.oauth;

import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corazonmio.cantame.domain.identityaccess.oauth.entity.OAuthIdentity;
import com.corazonmio.cantame.domain.identityaccess.oauth.enums.OAuthProvider;
import com.corazonmio.cantame.domain.identityaccess.oauth.record.RegisterOAuthUserCommand;
import com.corazonmio.cantame.domain.identityaccess.user.UserService;
import com.corazonmio.cantame.domain.identityaccess.user.entity.User;
import com.corazonmio.cantame.domain.identityaccess.user.exception.UserAlreadyExistsException;
import com.corazonmio.cantame.domain.identityaccess.user.record.CreateUserCommand;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OAuthServiceImpl implements OAuthService {
    private final OAuthRepository oAuthRepository;
    private final UserService userService;

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findUserByIdentityOrNull(OAuthProvider provider, String subject) {
        return oAuthRepository.findByProviderAndSubject(provider, subject)
                .map(OAuthIdentity::getUser);
    }

    @Override
    @Transactional
    public User registerUser(RegisterOAuthUserCommand command) {
        if (oAuthRepository.findByProviderAndSubject(command.provider(), command.subject()).isPresent()) throw new UserAlreadyExistsException();

        User user = userService.createUser(new CreateUserCommand(command.email(), command.displayName(), command.timezone()));

        try {
            oAuthRepository.saveAndFlush(new OAuthIdentity(user, command.provider(), command.subject()));
        } catch (DataIntegrityViolationException ex) {
            throw new UserAlreadyExistsException();
        }
        return user;
    }
}
