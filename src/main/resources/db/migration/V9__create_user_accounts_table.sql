CREATE TABLE user_accounts (
                               id BIGSERIAL PRIMARY KEY,

                               customer_id BIGINT NOT NULL UNIQUE,
                               password_hash VARCHAR(255) NOT NULL,
                               role VARCHAR(30) NOT NULL,
                               enabled BOOLEAN NOT NULL DEFAULT TRUE,

                               created_at TIMESTAMP NOT NULL,
                               updated_at TIMESTAMP NOT NULL,

                               CONSTRAINT fk_user_accounts_customer
                                   FOREIGN KEY (customer_id)
                                       REFERENCES customers(id),

                               CONSTRAINT chk_user_accounts_role
                                   CHECK (role IN ('CUSTOMER', 'ADMIN'))
);

CREATE INDEX idx_user_accounts_role
    ON user_accounts(role);