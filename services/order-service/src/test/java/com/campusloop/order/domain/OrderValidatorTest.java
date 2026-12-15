package com.campusloop.order.domain;

import com.campusloop.order.api.OrderRequest;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;

import static com.campusloop.order.TestOrders.line;
import static com.campusloop.order.TestOrders.order;
import static com.campusloop.order.TestOrders.payment;
import static com.campusloop.order.TestOrders.shipping;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Steps 1-3 of order processing: field rules, merging, merged limits (AC-13, AC-16, AC-16b). */
class OrderValidatorTest {

    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();
    /** "Now" is 15 December 2026. */
    private static final Clock DEC_2026 = Clock.fixed(Instant.parse("2026-12-15T12:00:00Z"), ZoneOffset.UTC);

    private final OrderValidator validator = new OrderValidator(FACTORY.getValidator(), DEC_2026);

    @AfterAll
    static void close() {
        FACTORY.close();
    }

    private Map<String, String> errorsOf(OrderRequest request) {
        try {
            validator.validate(request);
        } catch (InvalidOrderException e) {
            return e.fieldErrors();
        }
        throw new AssertionError("expected InvalidOrderException");
    }

    @Test
    void validOrderReturnsQuantitiesInAscendingIdOrder() {
        SortedMap<String, Integer> merged = validator.validate(order(line("cl-020", 1), line("cl-001", 2)));
        assertThat(merged).containsExactly(Map.entry("cl-001", 2), Map.entry("cl-020", 1));
    }

    @Test
    void mergesDuplicateLinesIgnoringCase() { // AC-16
        SortedMap<String, Integer> merged = validator.validate(order(line("cl-001", 1), line("CL-001", 2)));
        assertThat(merged).containsExactly(Map.entry("cl-001", 3));
    }

    @Test
    void limitIsCheckedAfterMerging() { // AC-16: 60 + 60 = 120 > 99
        assertThat(errorsOf(order(line("cl-020", 60), line("cl-020", 60))))
                .containsEntry("items", "At most 99 units per item (cl-020 has 120).");
        assertThat(validator.validate(order(line("cl-020", 60), line("cl-020", 39)))).containsEntry("cl-020", 99);
    }

    @Test
    void mergedSumSaturatesInsteadOfOverflowing() {
        assertThat(errorsOf(order(line("cl-020", Integer.MAX_VALUE), line("cl-020", 1)))).containsKey("items");
    }

    @Test
    void atMostFiftyDistinctItems() {
        List<OrderRequest.Line> lines = new ArrayList<>();
        for (int i = 1; i <= 51; i++) {
            lines.add(line("x-" + i, 1));
        }
        OrderRequest request = new OrderRequest(order().customer(), lines, shipping(), payment("12/30"));
        assertThat(errorsOf(request)).containsEntry("items", "An order can contain at most 50 different items.");
    }

    @Test
    void itemIdMustBeAsciiLettersDigitsOrHyphens() { // AC-16b
        assertThat(errorsOf(order(line("ćl-001", 1))))
                .containsEntry("items[0].itemId", "Item ID may contain only letters, digits and hyphens.");
        assertThat(errorsOf(order(line("cl 001", 1)))).containsKey("items[0].itemId");
    }

    @Test
    void reportsEveryMissingSection() { // AC-13
        assertThat(errorsOf(new OrderRequest(null, List.of(), null, null)))
                .containsKeys("customer", "items", "shipping", "payment");
    }

    @Test
    void reportsEachInvalidFieldByPath() { // AC-13
        OrderRequest request = new OrderRequest(
                new OrderRequest.Customer(" ", "not-an-email"),
                List.of(line("cl-001", 0)),
                new OrderRequest.Shipping("", "", null, "", "XX", "123"),
                new OrderRequest.Payment("", "4111", "13/30", "12"));
        assertThat(errorsOf(request)).containsOnlyKeys(
                "customer.name", "customer.email", "items[0].quantity",
                "shipping.recipientName", "shipping.addressLine1", "shipping.city", "shipping.state", "shipping.zip",
                "payment.cardHolderName", "payment.cardNumber", "payment.expirationDate", "payment.cvv");
    }

    @Test
    void enforcesColumnLengths() { // AC-13: anything that passes fits the database
        OrderRequest request = new OrderRequest(
                new OrderRequest.Customer("n".repeat(129), "a".repeat(250) + "@x.edu"),
                List.of(line("c".repeat(17), 1)),
                new OrderRequest.Shipping("r".repeat(129), "a".repeat(256), "b".repeat(256), "c".repeat(65), "OH", "43210"),
                new OrderRequest.Payment("h".repeat(129), "4111111111111111", "12/30", "123"));
        assertThat(errorsOf(request)).containsOnlyKeys(
                "customer.name", "customer.email", "items[0].itemId", "shipping.recipientName",
                "shipping.addressLine1", "shipping.addressLine2", "shipping.city", "payment.cardHolderName");
    }

    @Test
    void acceptsLimitsExactly() {
        OrderRequest request = new OrderRequest(
                new OrderRequest.Customer("n".repeat(128), "a".repeat(64) + "@" + "b".repeat(60) + ".edu"),
                List.of(line("c".repeat(16), 1)),
                new OrderRequest.Shipping("r".repeat(128), "a".repeat(255), "b".repeat(255), "c".repeat(64), "DC", "43210-1234"),
                new OrderRequest.Payment("h".repeat(128), "4".repeat(19), "12/26", "1234"));
        assertThat(validator.validate(request)).hasSize(1);
    }

    @Test
    void cardIsValidThroughItsExpiryMonth() {
        assertThat(validator.validate(new OrderRequest(order().customer(), List.of(line("cl-001", 1)),
                shipping(), payment("12/26")))).hasSize(1);
        assertThat(errorsOf(new OrderRequest(order().customer(), List.of(line("cl-001", 1)), shipping(),
                payment("11/26")))).containsEntry("payment.expirationDate", "The card has expired.");
    }

    @Test
    void nullRequestIsRejected() {
        assertThatThrownBy(() -> validator.validate(null)).isInstanceOf(InvalidOrderException.class);
    }
}
