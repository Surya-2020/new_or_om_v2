alter table if exists order_management.session
    add column vehicle_id  varchar,
    add column online_code varchar(100);
