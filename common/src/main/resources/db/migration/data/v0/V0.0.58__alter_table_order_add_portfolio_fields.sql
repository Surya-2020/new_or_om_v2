alter table order_management.order
    add column portfolio_id int8;

alter table order_management.order
    add column template_name varchar(255);
