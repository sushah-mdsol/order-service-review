package com.acme.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class OrderTest {

    private static final OrderLine LINE = new OrderLine(new Sku("WIDGET1"), 2, Money.ofCents(500, "USD"));

    @Test
    void lineTotalMultipliesByQuantity() {
        assertEquals(Money.ofCents(1000, "USD"), LINE.total());
    }

    @Test
    void orderDefensivelyCopiesLines() {
        List<OrderLine> lines = new ArrayList<>(List.of(LINE));
        Order order = new Order(UUID.randomUUID(), "c-1", lines, OrderStatus.NEW, Instant.EPOCH);
        lines.clear();
        assertEquals(1, order.lines().size());
    }

    @Test
    void orderNeedsAtLeastOneLine() {
        assertThrows(IllegalArgumentException.class,
                () -> new Order(UUID.randomUUID(), "c-1", List.of(), OrderStatus.NEW, Instant.EPOCH));
    }

    @Test
    void withStatusKeepsEverythingElse() {
        Order order = new Order(UUID.randomUUID(), "c-1", List.of(LINE), OrderStatus.NEW, Instant.EPOCH);
        Order paid = order.withStatus(OrderStatus.PAID);
        assertEquals(order.id(), paid.id());
        assertEquals(OrderStatus.PAID, paid.status());
    }
}
