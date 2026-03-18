ALTER TABLE order_management.bulk_order_master
ADD CONSTRAINT brand_id_uc UNIQUE (brand_id);