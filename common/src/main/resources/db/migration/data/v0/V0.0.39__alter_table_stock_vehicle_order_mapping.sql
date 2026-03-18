alter table if exists order_management.stock_vehicle_commission_number
    add column active boolean not null default true;

alter table if exists order_management.stock_vehicle_commission_number
    add constraint stock_vehicle_brand_fk
        foreign key (brand_id)
            references order_management.brand (id)
            on delete cascade;

alter table if exists order_management.stock_vehicle_commission_number
    drop constraint if exists fk_brand_id;
