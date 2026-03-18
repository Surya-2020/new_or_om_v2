alter table order_management.session
add column  is_loaded_by_onlinecode boolean default false;

alter table order_management.session
add column  currency varchar;