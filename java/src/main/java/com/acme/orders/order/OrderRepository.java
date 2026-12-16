package com.acme.orders.order;

import com.acme.orders.Order;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

    void save(Order order);

    Optional<Order> findById(UUID id);

    List<Order> findByCustomer(String customerId);
}
