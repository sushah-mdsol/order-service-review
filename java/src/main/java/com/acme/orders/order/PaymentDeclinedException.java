package com.acme.orders.order;

public class PaymentDeclinedException extends RuntimeException {

    public PaymentDeclinedException(String reason) {
        super("payment declined: " + reason);
    }
}
