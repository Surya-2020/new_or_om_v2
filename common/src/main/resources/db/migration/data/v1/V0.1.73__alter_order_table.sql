ALTER TABLE IF EXISTS order_management."order"
    ADD COLUMN body_builder_name character varying(255),
    ADD COLUMN body_builder_number character varying(255);
    
    