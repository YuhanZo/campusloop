package com.campusloop.order.domain;

import com.campusloop.order.api.OrderConfirmation;
import com.campusloop.order.api.OrderRequest;
import com.campusloop.order.inventory.InventoryClient;
import com.campusloop.order.inventory.InventoryItem;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Order processing (specs/api.md): validate, merge, check availability through the inventory API,
 * price from inventory, then place the order in one transaction. Adapted from the Lab 7-9
 * order-processing service.
 */
@Service
public class OrderService {

    private final OrderValidator validator;
    private final InventoryClient inventory;
    private final OrderPlacementService placement;

    public OrderService(OrderValidator validator, InventoryClient inventory, OrderPlacementService placement) {
        this.validator = validator;
        this.inventory = inventory;
        this.placement = placement;
    }

    public OrderConfirmation place(OrderRequest request) {
        SortedMap<String, Integer> quantities = validator.validate(request); // steps 1-3

        // 4. Look up each item, then merge again by the inventory's canonical ID, so one item always becomes
        //    one line, whatever IDs the client used. Recheck the limits on the result.
        SortedMap<String, InventoryItem> items = new TreeMap<>();
        SortedMap<String, Integer> byItem = new TreeMap<>();
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            InventoryItem item = inventory.getItem(entry.getKey());
            items.put(item.id(), item);
            OrderValidator.merge(byItem, item.id(), entry.getValue());
        }
        validator.checkLimits(byItem);

        // Availability: report every short line at once.
        List<PricedLine> lines = new ArrayList<>();
        List<Shortage> shortages = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : byItem.entrySet()) {
            InventoryItem item = items.get(entry.getKey());
            int requested = entry.getValue();
            if (requested > item.availableQuantity()) {
                shortages.add(new Shortage(item.id(), requested, item.availableQuantity()));
            }
            lines.add(PricedLine.of(item.id(), item.name(), item.price(), requested));
        }
        if (!shortages.isEmpty()) {
            throw new InsufficientStockException(shortages);
        }

        // 5. Total from inventory prices.
        BigDecimal total = lines.stream().map(PricedLine::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);

        // 6-7. One transaction: deduct stock, mock payment, persist.
        return placement.place(request, lines, total);
    }
}
