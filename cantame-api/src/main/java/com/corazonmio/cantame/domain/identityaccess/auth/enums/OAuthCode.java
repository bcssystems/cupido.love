package com.corazonmio.cantame.domain.identityaccess.auth.enums;

public enum OAuthCode {
    OAUTH_FAILED("oauth failed"),
    OAUTH_ACCESS_DENIED("access denied");   
    private final String message;

    OAuthCode(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}