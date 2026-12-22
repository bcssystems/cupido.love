package com.corazonmio.cantame.domain.identityaccess.cookie;

import jakarta.servlet.http.HttpServletResponse;

public interface CookieService {
    void setAuthCookies(HttpServletResponse response, String accessToken, String refreshToken);
    void setSignupCookie(HttpServletResponse response, String signupToken);
    void clearAuthCookies(HttpServletResponse response);
    void clearSignupCookie(HttpServletResponse response);
}
