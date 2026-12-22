package com.corazonmio.cupido.domain.identityaccess.auth.record;

public record RegisterCommand(
    String signupToken, 
    String displayName, 
    String timezone) {}
