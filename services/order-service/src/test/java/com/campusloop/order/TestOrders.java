package com.campusloop.order;

import com.campusloop.order.api.OrderRequest;

import java.util.Arrays;
import java.util.List;

/** Valid synthetic orders. The card number and CVV are distinctive so tests can search for them. */
public final class TestOrders {

    public static final String CARD_NUMBER = "4111222233334444";
    public static final String CVV = "987";

    private TestOrders() {
    }

    public static OrderRequest.Line line(String itemId, int quantity) {
        return new OrderRequest.Line(itemId, quantity);
    }

    public static OrderRequest order(OrderRequest.Line... lines) {
        return new OrderRequest(
                new OrderRequest.Customer("Alex Kim", "alex.kim@example.edu"),
                List.copyOf(Arrays.asList(lines)),
                shipping(),
                payment("12/30"));
    }

    public static OrderRequest.Shipping shipping() {
        return new OrderRequest.Shipping("Alex Kim", "45 College Rd", "Apt 4", "Columbus", "OH", "43210");
    }

    public static OrderRequest.Payment payment(String expirationDate) {
        return new OrderRequest.Payment("Alex Kim", CARD_NUMBER, expirationDate, CVV);
    }

    /** The JSON body for an order, with {@code itemsJson} inserted as-is (to send raw values such as 1.9). */
    public static String json(String itemsJson) {
        return """
                {"customer":{"name":"Alex Kim","email":"alex.kim@example.edu"},
                 "items":%s,
                 "shipping":{"recipientName":"Alex Kim","addressLine1":"45 College Rd","addressLine2":"Apt 4",
                             "city":"Columbus","state":"OH","zip":"43210"},
                 "payment":{"cardHolderName":"Alex Kim","cardNumber":"%s","expirationDate":"12/30","cvv":"%s"}}
                """.formatted(itemsJson, CARD_NUMBER, CVV);
    }
}
