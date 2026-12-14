package com.campusloop.order.domain;

import java.util.List;

/** Thrown before or inside the order transaction; inside, it rolls the transaction back. */
public class InsufficientStockException extends RuntimeException {

    private final List<Shortage> shortages;

    public InsufficientStockException(List<Shortage> shortages) {
        super("Insufficient stock: " + shortages);
        this.shortages = List.copyOf(shortages);
    }

    public List<Shortage> shortages() {
        return shortages;
    }
}
