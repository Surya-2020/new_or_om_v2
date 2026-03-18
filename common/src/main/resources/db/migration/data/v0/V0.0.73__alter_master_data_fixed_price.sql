ALTER TABLE order_management.master_data
DROP COLUMN fixed_price;

ALTER TABLE order_management.master_data
RENAME COLUMN net_price TO fixed_price;

UPDATE order_management.master_data
SET fixed_price=null
FROM order_management.brand
WHERE master_data.brand_id = brand.id
AND brand.fixed_price = false;

UPDATE order_management.master_data
SET discount_base_vehicle = null, discount_equipment = null
FROM order_management.brand
WHERE master_data.brand_id = brand.id
AND brand.fixed_price = true;



