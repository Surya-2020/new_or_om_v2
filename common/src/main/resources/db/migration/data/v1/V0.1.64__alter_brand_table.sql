alter table order_management.brand
    add matrix_fleet_code varchar(255);

update order_management.brand
set matrix_fleet_code='10005342'
where name = 'Radius'
  and organization_level = 'GB';

alter table if exists order_management.brand
    add constraint brand_matrix_fleet_code_unique unique (matrix_fleet_code);