alter TABLE IF EXISTS order_management.order_amendment
 add column customer_model_name varchar(255),
 add column customer_model_name_changed varchar(255),
 add column portfolio_id bigint,
 add column portfolio_id_changed bigint;