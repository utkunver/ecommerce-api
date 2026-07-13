CREATE TABLE inventories (
                             id BIGSERIAL PRIMARY KEY,
                             product_id BIGINT NOT NULL UNIQUE,
                             total_quantity INTEGER NOT NULL,
                             reserved_quantity INTEGER NOT NULL,
                             version BIGINT NOT NULL DEFAULT 0,
                             created_at TIMESTAMP NOT NULL,
                             updated_at TIMESTAMP NOT NULL,

                             CONSTRAINT fk_inventories_product
                                 FOREIGN KEY (product_id)
                                     REFERENCES products(id),

                             CONSTRAINT chk_inventory_total_quantity
                                 CHECK (total_quantity >= 0),

                             CONSTRAINT chk_inventory_reserved_quantity
                                 CHECK (reserved_quantity >= 0),

                             CONSTRAINT chk_inventory_reserved_not_greater_than_total
                                 CHECK (reserved_quantity <= total_quantity)
);