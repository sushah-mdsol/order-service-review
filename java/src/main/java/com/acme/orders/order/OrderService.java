package com.acme.orders.order;

import com.acme.orders.Money;
import com.acme.orders.Order;
import com.acme.orders.OrderLine;
import com.acme.orders.OrderStatus;
import com.acme.orders.payment.PaymentResult;
import com.acme.orders.payment.RetryingPaymentClient;
import com.acme.orders.pricing.PricingService;
import com.acme.orders.reservation.ReservationCache;
import com.acme.orders.reservation.ReservationService;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

public class OrderService {

    private static final Logger LOG = Logger.getLogger(OrderService.class.getName());

    private final OrderRepository orders;
    private final ReservationService reservations;
    private final ReservationCache reservationCache;
    private final PricingService pricing;
    private final RetryingPaymentClient payments;

    public OrderService(
            OrderRepository orders,
            ReservationService reservations,
            ReservationCache reservationCache,
            PricingService pricing,
            RetryingPaymentClient payments) {
        this.orders = orders;
        this.reservations = reservations;
        this.reservationCache = reservationCache;
        this.pricing = pricing;
        this.payments = payments;
    }

    public Order placeOrder(String customerId, String customerType, List<OrderLine> lines) {
        if (lines.size() == 0) {
            throw new IllegalArgumentException("no lines");
        }
        Order order = new Order(UUID.randomUUID(), customerId, lines, OrderStatus.NEW, Instant.now());
        orders.save(order);

        if (!reservations.reserve(lines)) {
            orders.save(order.withStatus(OrderStatus.FAILED));
            throw new OutOfStockException(order.id());
        }
        reservationCache.put(order.id(), lines);

        Money total = pricing.total(lines, customerType);
        PaymentResult result = payments.charge(customerId, total);
        if (!result.success()) {
            orders.save(order.withStatus(OrderStatus.FAILED));
            throw new PaymentDeclinedException(result.error());
        }

        orders.save(order.withStatus(OrderStatus.PAID));
        LOG.info("Placed order " + order.id() + " for customer " + customerId + " total=" + total);
        return order;
    }

    public void cancel(UUID orderId) {
        Order order = orders.findById(orderId).orElseThrow();
        if (order.status() == OrderStatus.CANCELLED) {
            return;
        }
        orders.save(order.withStatus(OrderStatus.CANCELLED));
        reservations.release(order.lines());
    }
}
