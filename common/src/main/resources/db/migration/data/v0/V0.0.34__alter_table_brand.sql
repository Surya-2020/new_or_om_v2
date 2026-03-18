alter table if exists order_management.brand
    add column enhanced_prebooking boolean default false;

alter table if exists order_management.brand
    add column quantity_discount_number varchar(255);

update order_management.brand
set enhanced_prebooking = true
where name = 'Knaus';

update order_management.brand
set quantity_discount_number = '04931200'
where name = 'Knaus';
