alter table if exists order_management.afab_order_queue
    add column priority int8 default 1;