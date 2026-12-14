package com.campusloop.order.api;

import java.math.BigDecimal;
import java.util.List;

/** 201 response body for a placed order. */
public record OrderConfirmation(String confirmationNumber, BigDecimal total, List<Line> lines) {

    public record Line(String itemId, String name, BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {
    }
}
