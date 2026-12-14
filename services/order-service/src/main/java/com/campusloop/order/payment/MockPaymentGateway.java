package com.campusloop.order.payment;

import com.campusloop.order.api.OrderRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Simulated payment: approves any card that passed validation and returns a mock reference.
 * Card data is used in memory only; it is never stored or logged. A real gateway would replace this class.
 */
@Component
public class MockPaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(MockPaymentGateway.class);

    public String charge(OrderRequest.Payment payment, BigDecimal amount) {
        String reference = "PAY-" + UUID.randomUUID();
        log.info("Mock payment approved: {} for {}", reference, amount);
        return reference;
    }
}
