package com.corazonmio.cantame.domain.user.record;

public record CreateUserCommand(
    String email,
    String displayName,
    String timezone
) {}
