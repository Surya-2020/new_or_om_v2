alter table if exists order_management.order
    add column created_in_afab boolean not null default false;
