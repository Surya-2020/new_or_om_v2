alter table if exists order_management.afab_failed_order
    add column type varchar(15);
alter table if exists order_management.afab_order_queue
    add column created_date timestamp;
