package com.campusloop.inventory.domain;

import java.math.BigDecimal;

/** An item as returned by the API (specs/api.md). */
public record Item(
        String id,
        String name,
        String description,
        String condition,
        BigDecimal price,
        int availableQuantity,
        String imageUrl,
        Category category,
        Seller seller
) {
    public record Category(String id, String name) {
    }

    public record Seller(long id, String displayName, String major, String classYear) {
    }
}
