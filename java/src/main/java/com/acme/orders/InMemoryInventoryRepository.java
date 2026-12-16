package com.acme.orders;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryInventoryRepository implements InventoryRepository {

    private final Map<Sku, Integer> stock = new ConcurrentHashMap<>();

    @Override
    public Optional<Integer> available(Sku sku) {
        return Optional.ofNullable(stock.get(sku));
    }

    @Override
    public void setAvailable(Sku sku, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("stock cannot be negative: " + quantity);
        }
        stock.put(sku, quantity);
    }
}
