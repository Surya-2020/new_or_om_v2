alter table if exists order_management.master_data
    add column consumed_volume bigint not null default 0;
