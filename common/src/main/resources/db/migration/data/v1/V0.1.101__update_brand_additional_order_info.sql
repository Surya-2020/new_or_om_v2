INSERT INTO order_management.brand_additional_order_info (created_by, created_date,
	last_modified_by, last_modified_date, brand_id, order_transmission)
SELECT 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, b.id, '{}'
FROM order_management.brand b
WHERE NOT EXISTS (
    SELECT 1
    FROM order_management.brand_additional_order_info ba
    WHERE ba.brand_id = b.id
);