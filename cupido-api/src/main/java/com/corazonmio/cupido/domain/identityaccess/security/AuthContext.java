package com.corazonmio.cupido.domain.identityaccess.security;

import java.util.UUID;

public record AuthContext(
    UUID userId, 
    UUID sessionId) {}
