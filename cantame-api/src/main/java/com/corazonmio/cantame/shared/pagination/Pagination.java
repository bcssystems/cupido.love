package com.corazonmio.cantame.shared.pagination;

import com.fasterxml.jackson.annotation.JsonProperty;

public sealed interface Pagination {
    @JsonProperty("type")
    String type();

    record Cursor(int limit, boolean hasNextPage, String nextCursor, String currentCursor)
            implements Pagination {
        @Override
        public String type() {
            return "cursor";
        }
    }

    record Offset(int page, int limit, long totalItems, int totalPages,
                  boolean hasNextPage, boolean hasPreviousPage) implements Pagination {
        @Override
        public String type() {
            return "offset";
        }
    }
}
