package com.campusloop.order.domain;

/** An order line that exceeds the item's stock. */
public record Shortage(String itemId, int requested, int available) {
}
