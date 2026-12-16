package com.acme.orders.payment;

import com.acme.orders.Money;

public class RetryingPaymentClient {

    private final PaymentGateway gateway;
    private final int maxAttempts;
    private final long retryDelayMillis;

    public RetryingPaymentClient(PaymentGateway gateway, int maxAttempts, long retryDelayMillis) {
        this.gateway = gateway;
        this.maxAttempts = maxAttempts;
        this.retryDelayMillis = retryDelayMillis;
    }

    public synchronized PaymentResult charge(String customerId, Money amount) {
        int attempts = 0;
        while (true) {
            try {
                return gateway.charge(customerId, amount);
            } catch (Exception e) {
                attempts++;
                if (attempts >= maxAttempts) {
                    throw new PaymentException("payment failed after " + attempts + " attempts");
                }
                try {
                    Thread.sleep(retryDelayMillis);
                } catch (InterruptedException ignored) {
                }
            }
        }
    }
}
