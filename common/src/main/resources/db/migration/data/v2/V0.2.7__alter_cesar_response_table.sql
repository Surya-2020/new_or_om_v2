ALTER TABLE IF EXISTS order_management.cesar_response_data
    ADD COLUMN customer_order_number varchar(50),
    ADD COLUMN commission_number varchar(50);