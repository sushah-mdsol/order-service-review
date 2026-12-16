package com.acme.orders.report;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.acme.orders.Money;
import com.acme.orders.Order;
import com.acme.orders.OrderLine;
import com.acme.orders.OrderStatus;
import com.acme.orders.Sku;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class OrderReportTest {

    private final OrderReport report = new OrderReport();

    private Order order(String customerId, int quantity) {
        return new Order(
                UUID.randomUUID(),
                customerId,
                List.of(new OrderLine(new Sku("WIDGET1"), quantity, Money.ofCents(100, "USD"))),
                OrderStatus.PAID,
                Instant.EPOCH);
    }

    @Test
    void sumsUnitsPerSku() {
        Map<Sku, Long> units = report.unitsSoldBySku(List.of(order("a", 2), order("b", 3)));

        assertEquals(5L, units.get(new Sku("WIDGET1")));
    }

    @Test
    void ranksCustomersByRevenue() {
        List<Map.Entry<String, Long>> top = report.topCustomers(List.of(order("a", 2), order("b", 3), order("c", 1)), 2);

        assertEquals("b", top.get(0).getKey());
        assertEquals("a", top.get(1).getKey());
    }
}
