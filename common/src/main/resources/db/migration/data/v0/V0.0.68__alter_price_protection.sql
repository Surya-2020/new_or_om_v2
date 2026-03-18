ALTER TABLE order_management.price_protection
    DROP COLUMN communication_date,
    ADD COLUMN price_protection_end DATE,
    ADD COLUMN reference_date VARCHAR(255);

ALTER TABLE order_management.price_protection
    RENAME COLUMN new_price_valid_from TO price_protection_start;