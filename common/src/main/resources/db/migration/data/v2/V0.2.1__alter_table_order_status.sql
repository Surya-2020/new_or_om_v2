alter table order_management.order_status
    add column level    int8 NOT NULL default 1,
    add column priority int8 NOT NULL default 1;
