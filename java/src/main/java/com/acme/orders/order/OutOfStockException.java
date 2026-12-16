package com.acme.orders.order;

import java.util.UUID;

public class OutOfStockException extends RuntimeException {

    public OutOfStockException(UUID orderId) {
        super("not enough stock for order " + orderId);
    }
}
