package com.campusloop.order.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/** The fields of an inventory item that orders need. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record InventoryItem(String id, String name, BigDecimal price, Integer availableQuantity) {
}
