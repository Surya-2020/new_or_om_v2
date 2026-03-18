create sequence order_management.dealer_order_number_seq as bigint
    start 1000000
    increment 1
    maxvalue 9999999
    minvalue 1000000
    cycle;
    
alter table if exists order_management."order"
add column dealer_order_number bigint default null;