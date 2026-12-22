package com.corazonmio.cantame.domain.identityaccess.auth.record;

public record RegisterCommand(
    String signupToken, 
    String displayName, 
    String timezone) {}
