CREATE SEQUENCE IF NOT EXISTS order_management.knaus_order_commission_number_sequence
    INCREMENT 1
    START 50561
    MINVALUE 1
    MAXVALUE 51999
    CACHE 1;

update order_management.brand
    set prebooking = false,
    commission_number_sequence = 'knaus_order_commission_number_sequence',
    commission_number_range = '50561',
    afab_area_code = '507'
    where name = 'Knaus';