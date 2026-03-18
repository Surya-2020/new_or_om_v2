INSERT INTO order_management.brand_features (created_by, created_date,
	last_modified_by, last_modified_date, brand_id, order_transmission_enabled)
SELECT 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, b.id, false
FROM order_management.brand b
WHERE NOT EXISTS (
    SELECT 1
    FROM order_management.brand_features bf
    WHERE bf.brand_id = b.id
);