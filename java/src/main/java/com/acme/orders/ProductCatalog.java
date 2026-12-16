package com.acme.orders;

import java.util.Optional;

public interface ProductCatalog {

    Optional<Product> find(Sku sku);
}
