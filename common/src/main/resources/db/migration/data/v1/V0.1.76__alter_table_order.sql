alter table order_management.order
    add column external_order_id varchar(255) unique;