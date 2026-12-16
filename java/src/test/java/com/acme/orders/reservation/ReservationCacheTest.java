package com.acme.orders.reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.acme.orders.InMemoryInventoryRepository;
import com.acme.orders.Money;
import com.acme.orders.OrderLine;
import com.acme.orders.Sku;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ReservationCacheTest {

    private final Sku sku = new Sku("WIDGET1");
    private final InMemoryInventoryRepository inventory = new InMemoryInventoryRepository();
    private final ReservationService service = new ReservationService(inventory);
    private final List<OrderLine> lines = List.of(new OrderLine(sku, 2, Money.ofCents(100, "USD")));

    @Test
    void expiredReservationReleasesStock() {
        inventory.setAvailable(sku, 3);
        ReservationCache cache = new ReservationCache(service, -1);
        cache.put(UUID.randomUUID(), lines);

        cache.expire();

        assertEquals(Optional.of(5), inventory.available(sku));
        assertTrue(cache.snapshot().isEmpty());
    }

    @Test
    void liveReservationIsKept() {
        inventory.setAvailable(sku, 3);
        ReservationCache cache = new ReservationCache(service, 60_000);
        cache.put(UUID.randomUUID(), lines);

        cache.expire();

        assertEquals(Optional.of(3), inventory.available(sku));
        assertEquals(1, cache.snapshot().size());
    }
}
