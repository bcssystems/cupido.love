package com.corazonmio.cupido.infrastructure.security;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.corazonmio.cupido.infrastructure.config.RateLimitProperties;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SensitiveRequestRateLimitFilter extends OncePerRequestFilter {
    private static final long WINDOW_MILLIS = 60_000L;
    private final RateLimitProperties properties;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String category = category(request.getRequestURI());
        if (!properties.enabled() || category == null) {
            chain.doFilter(request, response);
            return;
        }
        String key = category + ":" + request.getRemoteAddr();
        long now = System.currentTimeMillis();
        Window window = windows.compute(key, (ignored, current) -> {
            if (current == null || now - current.startedAt() >= WINDOW_MILLIS) return new Window(now, 1);
            return new Window(current.startedAt(), current.requests() + 1);
        });
        if (window.requests() > properties.requestsPerMinute()) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", "60");
            return;
        }
        chain.doFilter(request, response);
    }

    private String category(String uri) {
        if (uri.startsWith("/api/v1/invitations/") || uri.contains("/invitations")) return "invitations";
        if (uri.contains("/partner-pairs")) return "partner-pairs";
        if (uri.contains("/twins")) return "twins";
        if (uri.contains("/profile")) return "profile";
        if (uri.contains("/notifications")) return "notifications";
        return null;
    }

    private record Window(long startedAt, int requests) { }
}
