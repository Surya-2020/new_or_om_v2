alter table if exists order_management.brand
    add column fixed_price boolean not null default false;

alter table if exists order_management.brand
    add column commission_number_range varchar(50);

alter table if exists order_management.brand
    add column commission_number_sequence varchar(255);
