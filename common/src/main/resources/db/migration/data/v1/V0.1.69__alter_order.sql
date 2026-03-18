ALTER TABLE IF EXISTS order_management."order"
    ADD COLUMN invoice_no character varying(255),
    ADD COLUMN production_number character varying(255);