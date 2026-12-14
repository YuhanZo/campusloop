package com.campusloop.order.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** An order line priced from inventory (never from the client). */
public record PricedLine(String itemId, String name, BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {

    public static PricedLine of(String itemId, String name, BigDecimal unitPrice, int quantity) {
        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
        return new PricedLine(itemId, name, unitPrice.setScale(2, RoundingMode.HALF_UP), quantity, lineTotal);
    }
}
