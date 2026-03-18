CREATE SEQUENCE IF NOT EXISTS order_management.mbam_order_commission_number_sequence
    INCREMENT 1
    START 30000
    MINVALUE 1
    MAXVALUE 39999
    CACHE 1;

update order_management.brand set commission_number_sequence = 'mbam_order_commission_number_sequence' where name='MBAM';