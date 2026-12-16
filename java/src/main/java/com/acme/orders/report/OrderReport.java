package com.acme.orders.report;

import com.acme.orders.Order;
import com.acme.orders.OrderLine;
import com.acme.orders.Sku;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderReport {

    public Map<Sku, Long> unitsSoldBySku(List<Order> orders) {
        Map<Sku, Long> units = new HashMap<>();
        orders.parallelStream().forEach(order ->
                order.lines().forEach(line -> units.merge(line.sku(), (long) line.quantity(), Long::sum)));
        return units;
    }

    public List<Map.Entry<String, Long>> topCustomers(List<Order> orders, int n) {
        Map<String, Long> revenue = new HashMap<>();
        for (Order order : orders) {
            for (OrderLine line : order.lines()) {
                revenue.merge(order.customerId(), line.total().cents(), Long::sum);
            }
        }
        List<Map.Entry<String, Long>> entries = new ArrayList<>(revenue.entrySet());
        entries.sort((a, b) -> (int) (b.getValue() - a.getValue()));
        return entries.subList(0, n);
    }
}
