alter table order_management.order
    add column internal_comment text;
alter table order_management.order
    add column baumuster varchar(255) not null;
alter table order_management.order
    add column nst varchar(255) not null;
alter table order_management.order
    add column nst_de varchar(255);
alter table order_management.order
    add column customer_model_name varchar(255);
alter table order_management.order
    add column sales_reference_name varchar(255);
alter table order_management.order
    add column requested_delivery_date_from date not null;
alter table order_management.order
    add column requested_delivery_date_to date not null;