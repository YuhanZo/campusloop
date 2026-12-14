package com.campusloop.inventory.domain;

public class ItemNotFoundException extends RuntimeException {

    private final String itemId;

    public ItemNotFoundException(String itemId) {
        super("Item not found: " + itemId);
        this.itemId = itemId;
    }

    public String itemId() {
        return itemId;
    }
}
