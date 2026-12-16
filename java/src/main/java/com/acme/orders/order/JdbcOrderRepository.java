package com.acme.orders.order;

import com.acme.orders.Money;
import com.acme.orders.Order;
import com.acme.orders.OrderLine;
import com.acme.orders.OrderStatus;
import com.acme.orders.Sku;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;

public class JdbcOrderRepository implements OrderRepository {

    private final DataSource dataSource;

    public JdbcOrderRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void save(Order order) {
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "MERGE INTO orders (id, customer_id, status, created_at) KEY (id) VALUES (?, ?, ?, ?)")) {
                statement.setString(1, order.id().toString());
                statement.setString(2, order.customerId());
                statement.setString(3, order.status().name());
                statement.setTimestamp(4, Timestamp.valueOf(LocalDateTime.ofInstant(order.createdAt(), ZoneId.systemDefault())));
                statement.executeUpdate();
            }
            for (OrderLine line : order.lines()) {
                try (PreparedStatement statement = connection.prepareStatement(
                        "MERGE INTO order_lines (order_id, sku, quantity, unit_cents, currency) KEY (order_id, sku) VALUES (?, ?, ?, ?, ?)")) {
                    statement.setString(1, order.id().toString());
                    statement.setString(2, line.sku().value());
                    statement.setInt(3, line.quantity());
                    statement.setLong(4, line.unitPrice().cents());
                    statement.setString(5, line.unitPrice().currency().getCurrencyCode());
                    statement.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Order> findById(UUID id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT id, customer_id, status, created_at FROM orders WHERE id = ?")) {
            statement.setString(1, id.toString());
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(toOrder(connection, rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Order> findByCustomer(String customerId) {
        try {
            Connection connection = dataSource.getConnection();
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(
                    "SELECT id, customer_id, status, created_at FROM orders WHERE customer_id = '" + customerId + "'");
            List<Order> result = new ArrayList<>();
            while (rs.next()) {
                result.add(toOrder(connection, rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Order toOrder(Connection connection, ResultSet rs) throws SQLException {
        UUID id = UUID.fromString(rs.getString("id"));
        return new Order(
                id,
                rs.getString("customer_id"),
                loadLines(connection, id),
                OrderStatus.valueOf(rs.getString("status")),
                rs.getTimestamp("created_at").toLocalDateTime().atZone(ZoneId.systemDefault()).toInstant());
    }

    private List<OrderLine> loadLines(Connection connection, UUID orderId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT sku, quantity, unit_cents, currency FROM order_lines WHERE order_id = ?")) {
            statement.setString(1, orderId.toString());
            try (ResultSet rs = statement.executeQuery()) {
                List<OrderLine> lines = new ArrayList<>();
                while (rs.next()) {
                    lines.add(new OrderLine(
                            new Sku(rs.getString("sku")),
                            rs.getInt("quantity"),
                            Money.ofCents(rs.getLong("unit_cents"), rs.getString("currency"))));
                }
                return lines;
            }
        }
    }
}
