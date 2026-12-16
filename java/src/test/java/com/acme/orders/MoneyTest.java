package com.acme.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void addsSameCurrency() {
        assertEquals(Money.ofCents(350, "USD"), Money.ofCents(100, "USD").add(Money.ofCents(250, "USD")));
    }

    @Test
    void rejectsMixedCurrencies() {
        assertThrows(IllegalArgumentException.class, () -> Money.ofCents(100, "USD").add(Money.ofCents(100, "EUR")));
    }

    @Test
    void rejectsNegativeAmounts() {
        assertThrows(IllegalArgumentException.class, () -> Money.ofCents(-1, "USD"));
    }

    @Test
    void multiplyOverflowIsDetected() {
        assertThrows(ArithmeticException.class, () -> Money.ofCents(Long.MAX_VALUE, "USD").multiply(2));
    }
}
