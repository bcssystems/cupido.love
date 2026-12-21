package com.corazonmio.cantame.shared.response;

import java.time.Instant;

import com.corazonmio.cantame.shared.pagination.Pagination;
import com.fasterxml.jackson.annotation.JsonInclude;

public record ApiResponse<T>(
        boolean success,
        T data,
        @JsonInclude(JsonInclude.Include.NON_NULL) Pagination pagination,
        Instant timestamp) {

    public static <T> ApiResponse<T> of(T data) {
        return new ApiResponse<>(true, data, null, Instant.now());
    }

    public static <T> ApiResponse<T> of(T data, Pagination pagination) {
        return new ApiResponse<>(true, data, pagination, Instant.now());
    }
}
