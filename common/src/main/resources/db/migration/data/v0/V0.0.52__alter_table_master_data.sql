create sequence order_management.portfolio_id_seq as bigint
    start 100000
    increment 1
    maxvalue 999999
    minvalue 100000
    cycle;

alter table order_management.master_data
    add column portfolio_id bigint default nextval('order_management.portfolio_id_seq');

alter table order_management.master_data
    add constraint chk_portfolio_id_range
        check (portfolio_id >= 100000 and portfolio_id <= 999999);

alter table order_management.master_data
    add column hidden boolean not null default false;

alter table order_management.master_data
    add column type_restrictions jsonb not null default '[]';

alter table order_management.master_data
    add column range varchar(255);

alter table if exists order_management.master_data
    add column baumuster varchar(255);

alter table if exists order_management.master_data
    add column nst varchar(255);

alter table if exists order_management.master_data
    add column customer_model_name varchar(255);

alter table if exists order_management.master_data
    add column sales_reference_name varchar(255);

update order_management.master_data md
set baumuster            = m.baumuster,
    nst                  = m.nst,
    customer_model_name  = m.customer_model_name,
    sales_reference_name = m.sales_reference_name
from order_management.model m
where m.id = md.model_id;

alter table if exists order_management.master_data
    alter column baumuster set not null;

alter table if exists order_management.master_data
    alter column nst set not null;

alter table if exists order_management.master_data
    alter column customer_model_name set not null;
