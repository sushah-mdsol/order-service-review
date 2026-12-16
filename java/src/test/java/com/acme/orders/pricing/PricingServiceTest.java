package com.acme.orders.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.acme.orders.Money;
import com.acme.orders.OrderLine;
import com.acme.orders.Sku;
import java.util.List;
import org.junit.jupiter.api.Test;

class PricingServiceTest {

    private final PricingService pricing = new PricingService();

    private static OrderLine line(int quantity) {
        return new OrderLine(new Sku("WIDGET1"), quantity, Money.ofCents(1000, "USD"));
    }

    @Test
    void subtotalSumsLines() {
        assertEquals(Money.ofCents(3000, "USD"), pricing.subtotal(List.of(line(1), line(2))));
    }

    @Test
    void bulkOrdersGetTenPercentOff() {
        assertEquals(Money.ofCents(1100, "USD"), pricing.bulkDiscount(List.of(line(11))));
    }

    @Test
    void smallOrdersGetNoDiscount() {
        assertEquals(Money.zero(java.util.Currency.getInstance("USD")), pricing.bulkDiscount(List.of(line(2))));
    }

    @Test
    void governmentCustomersPayNoTax() {
        assertEquals(Money.zero(java.util.Currency.getInstance("USD")), pricing.tax(Money.ofCents(1000, "USD"), "GOV"));
    }

    @Test
    void totalIncludesTax() {
        assertEquals(Money.ofCents(1082, "USD"), pricing.total(List.of(line(1)), "RETAIL"));
    }
}
