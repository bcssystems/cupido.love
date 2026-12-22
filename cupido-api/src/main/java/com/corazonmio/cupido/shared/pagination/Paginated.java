package com.corazonmio.cupido.shared.pagination;

public record Paginated<T>(
    T data, Pagination pagination
) {}
