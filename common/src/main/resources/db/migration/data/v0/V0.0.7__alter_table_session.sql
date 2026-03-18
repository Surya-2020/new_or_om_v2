alter table order_management.session
    add column base_vehicle_price float8;
alter table order_management.session
    add column net_vehicle_price float8;
alter table order_management.session
    add column additional_options_price float8;
alter table order_management.session
    add column total_vehicle_price float8;
