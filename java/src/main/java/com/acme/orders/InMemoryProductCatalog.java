package com.acme.orders;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class InMemoryProductCatalog implements ProductCatalog {

    private final Map<Sku, Product> products;

    public InMemoryProductCatalog(Collection<Product> products) {
        this.products = products.stream().collect(Collectors.toUnmodifiableMap(Product::sku, Function.identity()));
    }

    @Override
    public Optional<Product> find(Sku sku) {
        return Optional.ofNullable(products.get(sku));
    }
}
