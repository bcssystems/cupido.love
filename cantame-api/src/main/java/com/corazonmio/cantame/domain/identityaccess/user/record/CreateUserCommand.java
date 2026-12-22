package com.corazonmio.cantame.domain.identityaccess.user.record;

public record CreateUserCommand(
    String email,
    String displayName,
    String timezone
) {}
