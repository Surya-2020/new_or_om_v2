alter table if exists order_management.order
    add column stock_vehicle_number varchar(255);

alter table if exists order_management.order
    rename column number to commission_number;