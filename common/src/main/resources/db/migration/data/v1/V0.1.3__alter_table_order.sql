alter table order_management.order
    alter column request type text using request::text;