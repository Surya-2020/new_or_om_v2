alter table if exists order_management.brand
    drop column nst_prefix;

alter table order_management.brand
    add column nst_prefixes jsonb not null default '[]';
