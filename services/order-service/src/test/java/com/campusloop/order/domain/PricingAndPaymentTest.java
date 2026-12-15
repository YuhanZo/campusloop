package com.campusloop.order.domain;

import com.campusloop.order.TestOrders;
import com.campusloop.order.payment.MockPaymentGateway;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PricingAndPaymentTest {

    @Test
    void lineTotalIsUnitPriceTimesQuantityToTheCent() {
        PricedLine line = PricedLine.of("cl-001", "Calculator", new BigDecimal("45"), 3);
        assertThat(line.unitPrice()).isEqualByComparingTo("45.00").hasToString("45.00");
        assertThat(line.lineTotal()).hasToString("135.00");
        assertThat(PricedLine.of("x", "x", new BigDecimal("9999.99"), 99).lineTotal()).hasToString("989999.01");
    }

    @Test
    void mockPaymentReturnsAReferenceWithoutCardData() { // AC-21
        String reference = new MockPaymentGateway().charge(TestOrders.payment("12/30"), new BigDecimal("10.00"));
        // Only "PAY-" and a random UUID: no room for card data.
        assertThat(reference).matches("PAY-[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");
    }

    @Test
    void paymentDetailsNeverPrintCardData() { // AC-21: safe if a payment object is ever logged
        assertThat(TestOrders.payment("12/30").toString()).isEqualTo("Payment[redacted]");
    }
}
