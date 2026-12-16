package com.acme.orders.reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.acme.orders.InMemoryInventoryRepository;
import com.acme.orders.Money;
import com.acme.orders.OrderLine;
import com.acme.orders.Sku;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ReservationServiceTest {

    private final Sku sku = new Sku("WIDGET1");
    private final InMemoryInventoryRepository inventory = new InMemoryInventoryRepository();
    private final ReservationService service = new ReservationService(inventory);

    private OrderLine line(int quantity) {
        return new OrderLine(sku, quantity, Money.ofCents(100, "USD"));
    }

    @Test
    void reservesWhenStockIsAvailable() {
        inventory.setAvailable(sku, 5);
        assertTrue(service.reserve(List.of(line(3))));
        assertEquals(Optional.of(2), inventory.available(sku));
    }

    @Test
    void refusesWhenStockIsInsufficient() {
        inventory.setAvailable(sku, 2);
        assertFalse(service.reserve(List.of(line(3))));
        assertEquals(Optional.of(2), inventory.available(sku));
    }

    @Test
    void releaseGivesStockBack() {
        inventory.setAvailable(sku, 2);
        service.release(List.of(line(3)));
        assertEquals(Optional.of(5), inventory.available(sku));
    }
}
