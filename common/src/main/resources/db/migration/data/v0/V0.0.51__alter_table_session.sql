truncate table order_management.session;

alter table if exists order_management.session
    add column baumuster varchar(255) not null;

alter table if exists order_management.session
    add column nst varchar(255) not null;

alter table if exists order_management.session
    add column data_language varchar(255) not null;

alter table order_management.session
    add column type_restrictions jsonb not null default '[]';

alter table if exists order_management.session
    add column configuration_date date not null;

alter table if exists order_management.session
    add column range varchar(255);

alter table if exists order_management.session
    add column sales_reference_name varchar(255) not null;