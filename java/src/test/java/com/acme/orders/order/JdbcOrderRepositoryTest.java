package com.acme.orders.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.acme.orders.Money;
import com.acme.orders.Order;
import com.acme.orders.OrderLine;
import com.acme.orders.OrderStatus;
import com.acme.orders.Sku;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcOrderRepositoryTest {

    private JdbcOrderRepository repository;

    @BeforeEach
    void setUp() throws SQLException, IOException {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        String schema = new String(getClass().getResourceAsStream("/schema.sql").readAllBytes());
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(schema);
        }
        repository = new JdbcOrderRepository(dataSource);
    }

    private Order order(String customerId) {
        return new Order(
                UUID.randomUUID(),
                customerId,
                List.of(new OrderLine(new Sku("WIDGET1"), 2, Money.ofCents(500, "USD"))),
                OrderStatus.NEW,
                Instant.now().truncatedTo(ChronoUnit.MILLIS));
    }

    @Test
    void savesAndFindsById() {
        Order order = order("c-1");
        repository.save(order);

        assertEquals(order, repository.findById(order.id()).orElseThrow());
    }

    @Test
    void findsByCustomer() {
        repository.save(order("c-1"));
        repository.save(order("c-1"));
        repository.save(order("c-2"));

        assertEquals(2, repository.findByCustomer("c-1").size());
    }

    @Test
    void unknownIdIsEmpty() {
        assertTrue(repository.findById(UUID.randomUUID()).isEmpty());
    }
}
