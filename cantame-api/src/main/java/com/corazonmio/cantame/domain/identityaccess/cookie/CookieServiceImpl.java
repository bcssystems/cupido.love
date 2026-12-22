package com.corazonmio.cantame.domain.identityaccess.cookie;

import java.time.Duration;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import com.corazonmio.cantame.infrastructure.config.CookieProperties;
import com.corazonmio.cantame.infrastructure.config.JwtProperties;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class CookieServiceImpl implements CookieService {
    public static final String ACCESS_COOKIE = "access_token";
    public static final String REFRESH_COOKIE = "refresh_token";
    public static final String SIGNUP_COOKIE = "signup_token";
    private static final String ROOT_PATH = "/";
    private static final String AUTH_PATH = "/api/v1/auth";
    private final CookieProperties cookies;
    private final JwtProperties jwt;

    public void setAuthCookies(HttpServletResponse response, String accessToken, String refreshToken) {
        add(response, ACCESS_COOKIE, accessToken, ROOT_PATH, jwt.access().expiration());
        add(response, REFRESH_COOKIE, refreshToken, AUTH_PATH, jwt.refresh().expiration());
    }

    public void setSignupCookie(HttpServletResponse response, String signupToken) {
        add(response, SIGNUP_COOKIE, signupToken, AUTH_PATH, jwt.signup().expiration());
    }

    public void clearAuthCookies(HttpServletResponse response) {
        add(response, ACCESS_COOKIE, "", ROOT_PATH, Duration.ZERO);
        add(response, REFRESH_COOKIE, "", AUTH_PATH, Duration.ZERO);
    }

    public void clearSignupCookie(HttpServletResponse response) {
        add(response, SIGNUP_COOKIE, "", AUTH_PATH, Duration.ZERO);
    }

    private void add(HttpServletResponse response, String name, String value, String path, Duration maxAge) {
        ResponseCookie cookie = ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(cookies.secure())
                .sameSite(cookies.sameSite())
                .path(path)
                .maxAge(maxAge)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
