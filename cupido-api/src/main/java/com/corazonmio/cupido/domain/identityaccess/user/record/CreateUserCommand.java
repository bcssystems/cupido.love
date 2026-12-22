package com.corazonmio.cupido.domain.identityaccess.user.record;

public record CreateUserCommand(
    String email,
    String displayName,
    String timezone
) {}
