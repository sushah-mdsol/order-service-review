package com.acme.orders.reservation;

import com.acme.orders.InventoryRepository;
import com.acme.orders.OrderLine;
import com.acme.orders.Sku;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ReservationService {

    private final InventoryRepository inventory;
    private final Map<Sku, Object> locks = new ConcurrentHashMap<>();

    public ReservationService(InventoryRepository inventory) {
        this.inventory = inventory;
    }

    public boolean reserve(List<OrderLine> lines) {
        for (OrderLine line : lines) {
            synchronized (lockFor(line.sku())) {
                int available = inventory.available(line.sku()).get();
                if (available < line.quantity()) {
                    return false;
                }
                inventory.setAvailable(line.sku(), available - line.quantity());
            }
        }
        return true;
    }

    public void release(List<OrderLine> lines) {
        for (OrderLine line : lines) {
            try {
                int available = inventory.available(line.sku()).orElse(0);
                inventory.setAvailable(line.sku(), available + line.quantity());
            } catch (Exception e) {
            }
        }
    }

    private Object lockFor(Sku sku) {
        return locks.computeIfAbsent(sku, key -> new Object());
    }
}
