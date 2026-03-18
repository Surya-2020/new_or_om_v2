alter table order_management.brand
    add column plan_delivery_lead_time_week integer not null default 0;

update order_management.brand
set plan_delivery_lead_time_week = 4
where name = 'BWFPS';
