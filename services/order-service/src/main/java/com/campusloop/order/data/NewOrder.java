package com.campusloop.order.data;

import java.math.BigDecimal;

/** Insert parameter for CUSTOMER_ORDER; MyBatis writes the generated ID back into it. */
public class NewOrder {

    private long id;
    private final String customerName;
    private final String customerEmail;
    private final BigDecimal total;
    private final String paymentReference;

    public NewOrder(String customerName, String customerEmail, BigDecimal total, String paymentReference) {
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.total = total;
        this.paymentReference = paymentReference;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getPaymentReference() {
        return paymentReference;
    }
}
