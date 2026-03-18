alter table if exists order_management.master_data
    add column csv_last_modification_date date;

alter table if exists order_management.master_data
    add column csv_generation_date date;
