CREATE TABLE orders (
    id          VARCHAR(36) PRIMARY KEY,
    customer_id VARCHAR(64) NOT NULL,
    status      VARCHAR(16) NOT NULL,
    created_at  TIMESTAMP NOT NULL
);

CREATE TABLE order_lines (
    order_id   VARCHAR(36) NOT NULL REFERENCES orders (id),
    sku        VARCHAR(12) NOT NULL,
    quantity   INT NOT NULL,
    unit_cents BIGINT NOT NULL,
    currency   VARCHAR(3) NOT NULL,
    PRIMARY KEY (order_id, sku)
);
