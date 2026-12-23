package com.corazonmio.cupido.domain.identityaccess.auth;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.web.csrf.CsrfToken;

import com.corazonmio.cupido.domain.identityaccess.auth.dto.request.RegisterRequest;
import com.corazonmio.cupido.domain.identityaccess.auth.record.AuthResult;
import com.corazonmio.cupido.domain.identityaccess.auth.record.AuthTokens;
import com.corazonmio.cupido.domain.identityaccess.auth.record.RegisterCommand;
import com.corazonmio.cupido.domain.identityaccess.cookie.CookieService;
import com.corazonmio.cupido.domain.identityaccess.cookie.CookieServiceImpl;
import com.corazonmio.cupido.domain.identityaccess.token.exception.InvalidTokenException;
import com.corazonmio.cupido.domain.identityaccess.token.TokenService;
import com.corazonmio.cupido.domain.identityaccess.user.dto.response.UserResponse;

import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final CookieService cookieService;
    private final TokenService tokenService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(
            @CookieValue(name = CookieServiceImpl.SIGNUP_COOKIE, required = false) String signupToken,
            @Valid @RequestBody RegisterRequest body,
            HttpServletResponse response) {
        AuthResult result = authService.register(new RegisterCommand(signupToken, body.displayName(), body.timezone()));

        cookieService.clearSignupCookie(response);
        cookieService.setAuthCookies(response,
                result.tokens().accessToken(), result.tokens().refreshToken());
        return UserResponse.from(result.user());
    }

    @GetMapping("/signup/status")
    public Map<String, Boolean> signupStatus(
            @CookieValue(name = CookieServiceImpl.SIGNUP_COOKIE, required = false) String signupToken,
            HttpServletResponse response) {
        if (signupToken == null || signupToken.isBlank()) return Map.of("ready", false);
        try {
            tokenService.verifySignupToken(signupToken);
            return Map.of("ready", true);
        } catch (InvalidTokenException ex) {
            cookieService.clearSignupCookie(response);
            return Map.of("ready", false);
        }
    }

    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }

    @PostMapping("/refresh")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void refresh(
            @CookieValue(name = CookieServiceImpl.REFRESH_COOKIE, required = false) String refreshToken,
            HttpServletResponse response) {
        try {
            AuthTokens tokens = authService.refresh(refreshToken);
            cookieService.setAuthCookies(response, tokens.accessToken(), tokens.refreshToken());
        } catch (InvalidTokenException ex) {
            cookieService.clearAuthCookies(response);
            throw ex;
        }
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(
            @CookieValue(name = CookieServiceImpl.REFRESH_COOKIE, required = false) String refreshToken,
            HttpServletResponse response) {
        authService.logout(refreshToken);
        cookieService.clearAuthCookies(response);
    }
}
