package com.corazonmio.cantame.domain.identityaccess.auth;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.corazonmio.cantame.domain.identityaccess.auth.dto.request.RegisterRequest;
import com.corazonmio.cantame.domain.identityaccess.auth.record.AuthResult;
import com.corazonmio.cantame.domain.identityaccess.auth.record.AuthTokens;
import com.corazonmio.cantame.domain.identityaccess.auth.record.RegisterCommand;
import com.corazonmio.cantame.domain.identityaccess.cookie.CookieService;
import com.corazonmio.cantame.domain.identityaccess.cookie.CookieServiceImpl;
import com.corazonmio.cantame.domain.identityaccess.token.exception.InvalidTokenException;
import com.corazonmio.cantame.domain.identityaccess.user.dto.response.UserResponse;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final CookieService cookieService;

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
