package com.acme.orders.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.acme.orders.Money;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class RetryingPaymentClientTest {

    private final Money amount = Money.ofCents(1000, "USD");

    @Test
    void retriesAfterTransientFailure() {
        AtomicInteger calls = new AtomicInteger();
        PaymentGateway gateway = (customerId, money) -> {
            if (calls.incrementAndGet() == 1) {
                throw new PaymentException("timeout");
            }
            return PaymentResult.approved("tx-1");
        };

        PaymentResult result = new RetryingPaymentClient(gateway, 3, 1).charge("c-1", amount);

        assertTrue(result.success());
        assertEquals(2, calls.get());
    }

    @Test
    void givesUpAfterMaxAttempts() {
        AtomicInteger calls = new AtomicInteger();
        PaymentGateway gateway = (customerId, money) -> {
            calls.incrementAndGet();
            throw new PaymentException("timeout");
        };

        assertThrows(PaymentException.class, () -> new RetryingPaymentClient(gateway, 3, 1).charge("c-1", amount));
        assertEquals(3, calls.get());
    }
}
