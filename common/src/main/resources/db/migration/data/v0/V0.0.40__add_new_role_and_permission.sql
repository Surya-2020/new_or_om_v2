insert into order_management.role (id, name)
values (15, 'OR_STOCK_VEHICLE');

insert into order_management.permission (id, name)
values (14, 'OR_STOCK_VEHICLE');

insert into order_management.role_permission (permission_id, role_id)
values (14, 15);
