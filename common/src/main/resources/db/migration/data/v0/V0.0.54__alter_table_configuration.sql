alter table if exists order_management.configuration
    add column contract_price float8 not null default 0;

alter table if exists order_management.configuration
    add column delta_weight_amount bigint;

alter table if exists order_management.configuration
    add column delta_weight_unit varchar(255);