CREATE UNIQUE INDEX uq_categories_normalized_name
    ON categories (LOWER(BTRIM(name)));

CREATE UNIQUE INDEX uq_brands_normalized_name
    ON brands (LOWER(BTRIM(name)));