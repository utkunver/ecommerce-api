CREATE TABLE carts (
                       id BIGSERIAL PRIMARY KEY,
                       customer_id BIGINT NOT NULL UNIQUE,
                       created_at TIMESTAMP NOT NULL,
                       updated_at TIMESTAMP NOT NULL,

                       CONSTRAINT fk_carts_customer
                           FOREIGN KEY (customer_id)
                               REFERENCES customers(id)
);

CREATE TABLE cart_items (
                            id BIGSERIAL PRIMARY KEY,
                            cart_id BIGINT NOT NULL,
                            product_id BIGINT NOT NULL,
                            quantity INTEGER NOT NULL,
                            created_at TIMESTAMP NOT NULL,
                            updated_at TIMESTAMP NOT NULL,

                            CONSTRAINT fk_cart_items_cart
                                FOREIGN KEY (cart_id)
                                    REFERENCES carts(id),

                            CONSTRAINT fk_cart_items_product
                                FOREIGN KEY (product_id)
                                    REFERENCES products(id),

                            CONSTRAINT uq_cart_items_cart_product
                                UNIQUE (cart_id, product_id),

                            CONSTRAINT chk_cart_items_quantity_positive
                                CHECK (quantity > 0)
);

CREATE INDEX idx_cart_items_cart_id
    ON cart_items(cart_id);

CREATE INDEX idx_cart_items_product_id
    ON cart_items(product_id);