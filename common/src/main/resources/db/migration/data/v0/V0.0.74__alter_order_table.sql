ALTER TABLE IF EXISTS order_management."order"
ALTER COLUMN  discount_base_vehicle  DROP NOT NULL,
ALTER COLUMN  discount_equipment  DROP NOT NULL;