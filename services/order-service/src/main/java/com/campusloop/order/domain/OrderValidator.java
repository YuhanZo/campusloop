package com.campusloop.order.domain;

import com.campusloop.order.api.OrderRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.YearMonth;
import java.util.Locale;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Steps 1-3 of order processing (specs/api.md): field rules, merge duplicate lines, merged limits.
 * Any failure throws {@link InvalidOrderException} (400).
 */
@Component
public class OrderValidator {

    static final int MAX_ITEMS = 50;
    static final int MAX_UNITS_PER_ITEM = 99;

    private final Validator validator;
    private final Clock clock;

    public OrderValidator(Validator validator, Clock clock) {
        this.validator = validator;
        this.clock = clock;
    }

    /** Returns the merged quantity per item ID, in ascending ID order. */
    public SortedMap<String, Integer> validate(OrderRequest request) {
        if (request == null) {
            throw new InvalidOrderException(Map.of("body", "An order is required."));
        }

        // 1. Field and line rules.
        Map<String, String> errors = new TreeMap<>();
        for (ConstraintViolation<OrderRequest> v : validator.validate(request)) {
            errors.putIfAbsent(v.getPropertyPath().toString(), v.getMessage());
        }
        String expiry = "payment.expirationDate";
        if (!errors.containsKey(expiry) && request.payment() != null && request.payment().expirationDate() != null
                && isExpired(request.payment().expirationDate())) {
            errors.put(expiry, "The card has expired.");
        }
        if (!errors.isEmpty()) {
            throw new InvalidOrderException(errors);
        }

        // 2. Merge duplicate lines. IDs are ASCII letters, digits and hyphens (checked above), so lower-casing
        //    matches the database's case-insensitive comparison. The sum saturates instead of overflowing.
        SortedMap<String, Integer> merged = new TreeMap<>();
        for (OrderRequest.Line line : request.items()) {
            merge(merged, line.itemId().toLowerCase(Locale.ROOT), line.quantity());
        }

        // 3. Merged limits.
        checkLimits(merged);
        return merged;
    }

    static void merge(SortedMap<String, Integer> quantities, String itemId, int quantity) {
        quantities.merge(itemId, quantity, (a, b) -> (int) Math.min((long) a + b, Integer.MAX_VALUE));
    }

    /** At most 50 items and 99 units per item, counted after merging. */
    public void checkLimits(SortedMap<String, Integer> quantities) {
        Map<String, String> errors = new TreeMap<>();
        if (quantities.size() > MAX_ITEMS) {
            errors.put("items", "An order can contain at most " + MAX_ITEMS + " different items.");
        }
        quantities.forEach((id, quantity) -> {
            if (quantity > MAX_UNITS_PER_ITEM) {
                errors.putIfAbsent("items", "At most " + MAX_UNITS_PER_ITEM + " units per item ("
                        + id + " has " + quantity + ").");
            }
        });
        if (!errors.isEmpty()) {
            throw new InvalidOrderException(errors);
        }
    }

    /** MM/YY is valid through the end of that month. The format itself is checked by @Pattern. */
    private boolean isExpired(String mmYy) {
        if (!mmYy.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            return false;
        }
        YearMonth card = YearMonth.of(2000 + Integer.parseInt(mmYy.substring(3)), Integer.parseInt(mmYy.substring(0, 2)));
        return card.isBefore(YearMonth.now(clock));
    }
}
