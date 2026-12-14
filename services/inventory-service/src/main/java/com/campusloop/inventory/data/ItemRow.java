package com.campusloop.inventory.data;

import com.campusloop.inventory.domain.Item;

import java.math.BigDecimal;

/** One joined row of ITEM, CATEGORY and SELLER. */
public record ItemRow(
        String id,
        String name,
        String description,
        String condition,
        BigDecimal price,
        int availableQuantity,
        String imageUrl,
        String categoryId,
        String categoryName,
        long sellerId,
        String sellerName,
        String sellerMajor,
        String sellerClassYear
) {
    public Item toItem() {
        return new Item(id, name, description, condition, price, availableQuantity, imageUrl,
                new Item.Category(categoryId, categoryName),
                new Item.Seller(sellerId, sellerName, sellerMajor, sellerClassYear));
    }
}
