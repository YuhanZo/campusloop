package com.campusloop.order.domain;

import com.campusloop.order.api.OrderConfirmation;
import com.campusloop.order.api.OrderRequest;
import com.campusloop.order.data.NewOrder;
import com.campusloop.order.data.OrderMapper;
import com.campusloop.order.payment.MockPaymentGateway;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/**
 * Step 6: stock deduction and order persistence commit together or not at all.
 * A separate bean so the transaction proxy applies. Adapted from the Lab 9 OrderPlacementService.
 */
@Service
public class OrderPlacementService {

    private final OrderMapper mapper;
    private final MockPaymentGateway payments;

    public OrderPlacementService(OrderMapper mapper, MockPaymentGateway payments) {
        this.mapper = mapper;
        this.payments = payments;
    }

    @Transactional
    public OrderConfirmation place(OrderRequest request, List<PricedLine> lines, BigDecimal total) {
        // Ascending item ID order: concurrent orders lock rows in the same order, so they cannot deadlock.
        List<PricedLine> sorted = lines.stream().sorted(Comparator.comparing(PricedLine::itemId)).toList();
        for (PricedLine line : sorted) {
            // The conditional update rechecks stock under the row lock.
            if (mapper.deductStock(line.itemId(), line.quantity()) != 1) {
                Integer available = mapper.lockAvailableQuantity(line.itemId());
                // Unchecked: rolls back every deduction made so far.
                throw new InsufficientStockException(List.of(
                        new Shortage(line.itemId(), line.quantity(), available == null ? 0 : available)));
            }
        }

        String paymentReference = payments.charge(request.payment(), total);

        NewOrder order = new NewOrder(request.customer().name().strip(), request.customer().email().strip(),
                total, paymentReference);
        mapper.insertOrder(order);
        String confirmationNumber = String.format("CL-%06d", order.getId());
        mapper.setConfirmationNumber(order.getId(), confirmationNumber);
        for (PricedLine line : sorted) {
            mapper.insertLine(order.getId(), line);
        }
        mapper.insertShipping(order.getId(), request.shipping());

        return new OrderConfirmation(confirmationNumber, total, sorted.stream()
                .map(l -> new OrderConfirmation.Line(l.itemId(), l.name(), l.unitPrice(), l.quantity(), l.lineTotal()))
                .toList());
    }
}
