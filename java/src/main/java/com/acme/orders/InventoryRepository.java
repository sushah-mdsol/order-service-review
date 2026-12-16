package com.acme.orders;

import java.util.Optional;

public interface InventoryRepository {

    Optional<Integer> available(Sku sku);

    void setAvailable(Sku sku, int quantity);
}
