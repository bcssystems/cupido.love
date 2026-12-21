package com.corazonmio.cantame.shared.pagination;

public record Paginated<T>(
    T data, Pagination pagination
) {}
