package com.acme.orders.payment;

import com.acme.orders.Money;

public interface PaymentGateway {

    PaymentResult charge(String customerId, Money amount);
}
