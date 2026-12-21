package com.corazonmio.cantame.shared.response;

import java.time.Instant;

public record ApiError(
        boolean success,
        int statusCode,
        Object message,
        Instant timestamp,
        String path) {

    public static ApiError of(int statusCode, Object message, String path) {
        return new ApiError(false, statusCode, message, Instant.now(), path);
    }
}
