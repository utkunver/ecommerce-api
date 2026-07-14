CREATE TABLE customers (
                           id BIGSERIAL PRIMARY KEY,
                           first_name VARCHAR(100) NOT NULL,
                           last_name VARCHAR(100) NOT NULL,
                           email VARCHAR(255) NOT NULL,
                           phone VARCHAR(30),
                           active BOOLEAN NOT NULL,
                           created_at TIMESTAMP NOT NULL,
                           updated_at TIMESTAMP NOT NULL
);

CREATE UNIQUE INDEX uq_customers_normalized_email
    ON customers (LOWER(BTRIM(email)));

CREATE TABLE addresses (
                           id BIGSERIAL PRIMARY KEY,
                           customer_id BIGINT NOT NULL,
                           title VARCHAR(100) NOT NULL,
                           recipient_name VARCHAR(200) NOT NULL,
                           phone VARCHAR(30) NOT NULL,
                           address_line VARCHAR(500) NOT NULL,
                           city VARCHAR(100) NOT NULL,
                           district VARCHAR(100) NOT NULL,
                           postal_code VARCHAR(20),
                           country VARCHAR(100) NOT NULL,
                           active BOOLEAN NOT NULL,
                           created_at TIMESTAMP NOT NULL,
                           updated_at TIMESTAMP NOT NULL,

                           CONSTRAINT fk_addresses_customer
                               FOREIGN KEY (customer_id)
                                   REFERENCES customers(id)
);

CREATE INDEX idx_addresses_customer_id
    ON addresses(customer_id);

CREATE INDEX idx_addresses_customer_active
    ON addresses(customer_id, active);