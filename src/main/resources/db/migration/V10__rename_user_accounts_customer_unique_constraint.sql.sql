ALTER TABLE user_accounts
    RENAME CONSTRAINT user_accounts_customer_id_key
        TO uq_user_accounts_customer;