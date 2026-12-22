package com.corazonmio.cantame.domain.identityaccess.auth.oauth;

import java.io.IOException;
import java.util.Locale;
import java.util.Objects;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import com.corazonmio.cantame.domain.identityaccess.auth.AuthService;
import com.corazonmio.cantame.domain.identityaccess.auth.record.AuthTokens;
import com.corazonmio.cantame.domain.identityaccess.cookie.CookieService;
import com.corazonmio.cantame.domain.identityaccess.oauth.OAuthService;
import com.corazonmio.cantame.domain.identityaccess.oauth.enums.OAuthProvider;
import com.corazonmio.cantame.domain.identityaccess.token.TokenService;
import com.corazonmio.cantame.infrastructure.config.FrontendProperties;
import com.corazonmio.cantame.shared.exception.AppException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuthSuccessHandler implements AuthenticationSuccessHandler {

    private final OAuthService oAuthService;
    private final AuthService authService;
    private final TokenService tokenService;
    private final CookieService cookieService;
    private final FrontendProperties frontend;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        HttpSession httpSession = request.getSession(false);
        if (httpSession != null) httpSession.invalidate();
        SecurityContextHolder.clearContext();

        try {
            var token = (OAuth2AuthenticationToken) authentication;
            OAuthProvider provider = OAuthProvider.valueOf(
                    token.getAuthorizedClientRegistrationId().toUpperCase(Locale.ROOT));
            var principal = (OidcUser) token.getPrincipal();

            var existing = oAuthService.findUserByIdentityOrNull(provider, principal.getSubject());
            if (existing.isPresent()) {
                AuthTokens tokens = authService.startSession(existing.get().getUserId());
                cookieService.clearSignupCookie(response);
                cookieService.setAuthCookies(response, tokens.accessToken(), tokens.refreshToken());
                redirect(response, frontend.successPath(), null);
                return;
            }

            if (!Boolean.TRUE.equals(principal.getEmailVerified()) || principal.getEmail() == null) {
                redirect(response, frontend.errorPath(), "email_not_verified");
                return;
            }

            String signupToken = tokenService.generateSignupToken(provider, principal.getSubject(),
                    principal.getEmail(), Objects.requireNonNullElse(principal.getFullName(), ""));
            cookieService.setSignupCookie(response, signupToken);
            redirect(response, frontend.signupPath(), null);
        } catch (AppException ex) {
            log.warn("OAuth login rejected: {}", ex.getMessage());
            redirect(response, frontend.errorPath(), "login_rejected");
        } catch (Exception ex) {
            log.error("OAuth login failed", ex);
            redirect(response, frontend.errorPath(), "server_error");
        }
    }

    private void redirect(HttpServletResponse response, String path, String error) throws IOException {
        UriComponentsBuilder url = UriComponentsBuilder.fromUriString(frontend.baseUrl()).path(path);
        if (error != null) {
            url.queryParam("error", error);
        }
        response.sendRedirect(url.build().toUriString());
    }
}

