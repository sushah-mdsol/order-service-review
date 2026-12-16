package com.acme.orders.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.acme.orders.InMemoryInventoryRepository;
import com.acme.orders.Money;
import com.acme.orders.Order;
import com.acme.orders.OrderLine;
import com.acme.orders.OrderStatus;
import com.acme.orders.Sku;
import com.acme.orders.payment.PaymentGateway;
import com.acme.orders.payment.PaymentResult;
import com.acme.orders.payment.RetryingPaymentClient;
import com.acme.orders.pricing.PricingService;
import com.acme.orders.reservation.ReservationCache;
import com.acme.orders.reservation.ReservationService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderServiceTest {

    private final Sku sku = new Sku("WIDGET1");
    private final InMemoryInventoryRepository inventory = new InMemoryInventoryRepository();
    private final InMemoryOrderRepository orders = new InMemoryOrderRepository();
    private PaymentGateway gateway = (customerId, amount) -> PaymentResult.approved("tx-1");
    private OrderService service;

    @BeforeEach
    void setUp() {
        inventory.setAvailable(sku, 10);
        ReservationService reservations = new ReservationService(inventory);
        service = new OrderService(
                orders,
                reservations,
                new ReservationCache(reservations, 60_000),
                new PricingService(),
                new RetryingPaymentClient((customerId, amount) -> gateway.charge(customerId, amount), 3, 1));
    }

    private List<OrderLine> lines(int quantity) {
        return List.of(new OrderLine(sku, quantity, Money.ofCents(1000, "USD")));
    }

    @Test
    void placesAnOrderAndReservesStock() {
        Order order = service.placeOrder("c-1", "RETAIL", lines(3));

        assertEquals(OrderStatus.PAID, orders.findById(order.id()).orElseThrow().status());
        assertEquals(Optional.of(7), inventory.available(sku));
    }

    @Test
    void failsWhenOutOfStock() {
        assertThrows(OutOfStockException.class, () -> service.placeOrder("c-1", "RETAIL", lines(11)));
        assertEquals(Optional.of(10), inventory.available(sku));
    }

    @Test
    void failsWhenPaymentIsDeclined() {
        gateway = (customerId, amount) -> PaymentResult.declined("insufficient funds");

        assertThrows(PaymentDeclinedException.class, () -> service.placeOrder("c-1", "RETAIL", lines(3)));
    }

    @Test
    void cancelReleasesStock() {
        Order order = service.placeOrder("c-1", "RETAIL", lines(3));

        service.cancel(order.id());

        assertEquals(Optional.of(10), inventory.available(sku));
    }
}
