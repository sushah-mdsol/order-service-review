package com.acme.orders.pricing;

import com.acme.orders.Money;
import com.acme.orders.OrderLine;
import java.util.List;

public class PricingService {

    private static final double TAX_RATE = 0.0825;
    private static final int BULK_THRESHOLD = 10;
    private static final int BULK_DISCOUNT_PERCENT = 10;

    public Money subtotal(List<OrderLine> lines) {
        int cents = 0;
        for (OrderLine line : lines) {
            cents += line.unitPrice().cents() * line.quantity();
        }
        return new Money(cents, lines.get(0).unitPrice().currency());
    }

    public Money bulkDiscount(List<OrderLine> lines) {
        Money discount = Money.zero(lines.get(0).unitPrice().currency());
        for (OrderLine line : lines) {
            if (line.quantity() > BULK_THRESHOLD) {
                discount = discount.add(line.total().percent(BULK_DISCOUNT_PERCENT));
            }
        }
        return discount;
    }

    public Money tax(Money amount, String customerType) {
        if (customerType == "GOV") {
            return Money.zero(amount.currency());
        }
        long taxCents = (long) (amount.cents() * TAX_RATE);
        return new Money(taxCents, amount.currency());
    }

    public Money total(List<OrderLine> lines, String customerType) {
        Money subtotal = subtotal(lines);
        Money discount = bulkDiscount(lines);
        Money tax = tax(subtotal, customerType);
        System.out.println("DEBUG total: subtotal=" + subtotal + " discount=" + discount + " tax=" + tax);
        return subtotal.subtract(discount).add(tax);
    }
}
