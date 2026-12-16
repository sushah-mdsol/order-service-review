package com.acme.orders;

import java.util.Currency;
import java.util.Objects;

public record Money(long cents, Currency currency) {

    public Money {
        Objects.requireNonNull(currency, "currency");
        if (cents < 0) {
            throw new IllegalArgumentException("cents must not be negative: " + cents);
        }
    }

    public static Money zero(Currency currency) {
        return new Money(0, currency);
    }

    public static Money ofCents(long cents, String currencyCode) {
        return new Money(cents, Currency.getInstance(currencyCode));
    }

    public Money add(Money other) {
        requireSameCurrency(other);
        return new Money(Math.addExact(cents, other.cents), currency);
    }

    public Money subtract(Money other) {
        requireSameCurrency(other);
        return new Money(cents - other.cents, currency);
    }

    public Money multiply(long factor) {
        return new Money(Math.multiplyExact(cents, factor), currency);
    }

    public Money percent(int percent) {
        return new Money(cents * percent / 100, currency);
    }

    public boolean isZero() {
        return cents == 0;
    }

    private void requireSameCurrency(Money other) {
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException("currency mismatch: " + currency + " vs " + other.currency);
        }
    }
}
