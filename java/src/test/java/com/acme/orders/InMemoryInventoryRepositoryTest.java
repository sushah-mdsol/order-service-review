package com.acme.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class InMemoryInventoryRepositoryTest {

    private final InMemoryInventoryRepository repository = new InMemoryInventoryRepository();
    private final Sku sku = new Sku("WIDGET1");

    @Test
    void unknownSkuIsEmpty() {
        assertTrue(repository.available(sku).isEmpty());
    }

    @Test
    void storesAvailableQuantity() {
        repository.setAvailable(sku, 7);
        assertEquals(Optional.of(7), repository.available(sku));
    }

    @Test
    void rejectsNegativeStock() {
        assertThrows(IllegalArgumentException.class, () -> repository.setAvailable(sku, -1));
    }
}
