package com.acme.orders.reservation;

import com.acme.orders.OrderLine;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ReservationCache {

    public record Reservation(List<OrderLine> lines, long expiresAtMillis) {
    }

    private final Map<UUID, Reservation> reservations = new HashMap<>();
    private final ReservationService reservationService;
    private final long ttlMillis;

    public ReservationCache(ReservationService reservationService, long ttlMillis) {
        this.reservationService = reservationService;
        this.ttlMillis = ttlMillis;
        Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(this::expire, 1, 1, TimeUnit.MINUTES);
    }

    public void put(UUID orderId, List<OrderLine> lines) {
        reservations.put(orderId, new Reservation(lines, System.currentTimeMillis() + ttlMillis));
    }

    public void remove(UUID orderId) {
        reservations.remove(orderId);
    }

    public Map<UUID, Reservation> snapshot() {
        return reservations;
    }

    public void expire() {
        for (Map.Entry<UUID, Reservation> entry : reservations.entrySet()) {
            if (entry.getValue().expiresAtMillis() < System.currentTimeMillis()) {
                reservationService.release(entry.getValue().lines());
                reservations.remove(entry.getKey());
            }
        }
    }
}
