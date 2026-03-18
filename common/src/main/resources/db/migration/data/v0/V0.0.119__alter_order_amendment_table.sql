ALTER TABLE IF EXISTS order_management.order_amendment
    ADD COLUMN consuming_market character varying(255),
    ADD COLUMN consuming_market_changed character varying(255);