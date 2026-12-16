package com.acme.orders;

public record Product(Sku sku, String name, Money unitPrice) {
}
