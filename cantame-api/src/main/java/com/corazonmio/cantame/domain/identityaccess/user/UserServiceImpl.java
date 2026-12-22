package com.corazonmio.cantame.domain.identityaccess.user;

import java.time.ZoneId;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corazonmio.cantame.domain.identityaccess.user.entity.User;
import com.corazonmio.cantame.domain.identityaccess.user.exception.InvalidTimezoneException;
import com.corazonmio.cantame.domain.identityaccess.user.exception.UserAlreadyExistsException;
import com.corazonmio.cantame.domain.identityaccess.user.exception.UserNotFoundException;
import com.corazonmio.cantame.domain.identityaccess.user.record.CreateUserCommand;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    @Transactional
    public User createUser(CreateUserCommand command) {
        String email = command.email().trim().toLowerCase(Locale.ROOT);
        validateTimezone(command.timezone());

        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException();
        }

        User user = new User(command.displayName(), command.timezone());
        user.setEmail(email);

        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            throw new UserAlreadyExistsException();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getUserByIdOrNull(UUID id) {
        return userRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserByIdOrThrow(UUID id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    private void validateTimezone(String timezone) {
        if (timezone == null || !ZoneId.getAvailableZoneIds().contains(timezone)) {
            throw new InvalidTimezoneException(timezone);
        }
    }
}
