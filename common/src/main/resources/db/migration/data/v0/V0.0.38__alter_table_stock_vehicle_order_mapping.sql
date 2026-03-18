alter table order_management.stock_vehicle_commission_number
    add column brand_id bigserial;

update order_management.stock_vehicle_commission_number
set brand_id = (
    select id
    from order_management.brand b
    where b.name = 'Knaus'
);

alter table order_management.stock_vehicle_commission_number
    add constraint fk_brand_id
        foreign key (brand_id) references brand (id)
            on delete cascade;
