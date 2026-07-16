CREATE TABLE orders (
                        id BIGSERIAL PRIMARY KEY,
                        order_number VARCHAR(36) NOT NULL UNIQUE,
                        customer_id BIGINT NOT NULL,
                        status VARCHAR(30) NOT NULL,
                        total_amount NUMERIC(19, 2) NOT NULL,

                        recipient_name VARCHAR(200) NOT NULL,
                        recipient_phone VARCHAR(30) NOT NULL,
                        shipping_address_line VARCHAR(500) NOT NULL,
                        shipping_city VARCHAR(100) NOT NULL,
                        shipping_district VARCHAR(100) NOT NULL,
                        shipping_postal_code VARCHAR(20),
                        shipping_country VARCHAR(100) NOT NULL,

                        created_at TIMESTAMP NOT NULL,
                        updated_at TIMESTAMP NOT NULL,

                        CONSTRAINT fk_orders_customer
                            FOREIGN KEY (customer_id)
                                REFERENCES customers(id),

                        CONSTRAINT chk_orders_total_amount_positive
                            CHECK (total_amount > 0),

                        CONSTRAINT chk_orders_status
                            CHECK (
                                status IN (
                                           'PENDING_PAYMENT',
                                           'PAID',
                                           'CANCELLED'
                                    )
                                )
);

CREATE TABLE order_items (
                             id BIGSERIAL PRIMARY KEY,
                             order_id BIGINT NOT NULL,
                             product_id BIGINT NOT NULL,
                             product_name VARCHAR(200) NOT NULL,
                             product_sku VARCHAR(64) NOT NULL,
                             unit_price NUMERIC(19, 2) NOT NULL,
                             quantity INTEGER NOT NULL,
                             line_total NUMERIC(19, 2) NOT NULL,
                             created_at TIMESTAMP NOT NULL,
                             updated_at TIMESTAMP NOT NULL,

                             CONSTRAINT fk_order_items_order
                                 FOREIGN KEY (order_id)
                                     REFERENCES orders(id),

                             CONSTRAINT fk_order_items_product
                                 FOREIGN KEY (product_id)
                                     REFERENCES products(id),

                             CONSTRAINT uq_order_items_order_product
                                 UNIQUE (order_id, product_id),

                             CONSTRAINT chk_order_items_unit_price_positive
                                 CHECK (unit_price > 0),

                             CONSTRAINT chk_order_items_quantity_positive
                                 CHECK (quantity > 0),

                             CONSTRAINT chk_order_items_line_total_positive
                                 CHECK (line_total > 0)
);

CREATE INDEX idx_orders_customer_id
    ON orders(customer_id);

CREATE INDEX idx_orders_customer_created_at
    ON orders(customer_id, created_at DESC);

CREATE INDEX idx_orders_status
    ON orders(status);

CREATE INDEX idx_order_items_order_id
    ON order_items(order_id);

CREATE INDEX idx_order_items_product_id
    ON order_items(product_id);