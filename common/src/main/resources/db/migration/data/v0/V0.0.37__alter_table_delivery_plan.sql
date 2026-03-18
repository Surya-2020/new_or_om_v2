alter table if exists order_management.delivery_plan
    add column reviewed boolean not null default true;

alter table if exists order_management.delivery_plan
    add column changed_date date;
