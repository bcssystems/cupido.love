package com.corazonmio.cantame.domain.identityaccess.auth.oauth;

import java.io.IOException;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import com.corazonmio.cantame.domain.identityaccess.auth.enums.OAuthCode;
import com.corazonmio.cantame.infrastructure.config.FrontendProperties;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuthFailureHandler implements AuthenticationFailureHandler {
    private final FrontendProperties frontend;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException exception) throws IOException {
        String code = OAuthCode.OAUTH_FAILED.getMessage();
        if (exception instanceof OAuth2AuthenticationException oauth
                && OAuthCode.OAUTH_ACCESS_DENIED.getMessage().equals(oauth.getError().getErrorCode())) {
            code = OAuthCode.OAUTH_ACCESS_DENIED.getMessage();
        }
        log.warn("OAuth authentication failed: {}", code);

        response.sendRedirect(UriComponentsBuilder.fromUriString(frontend.baseUrl())
                .path(frontend.errorPath())
                .queryParam("error", code)
                .build().toUriString());
    }
}
