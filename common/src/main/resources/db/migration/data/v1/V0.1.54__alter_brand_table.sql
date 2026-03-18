alter table order_management.brand
add selling_organization_level varchar(255);

alter table order_management.brand
add organization_level varchar(255);

update order_management.brand
set selling_organization_level='MB HQ Direct Sales' , organization_level='DE'
where name in ('Knaus', 'Hymer', 'Kabe', 'BWFPS', 'Eura Mobil', 'Sixt', 'Tremonia', 'MBAM');

update order_management.brand
set selling_organization_level='MOC Direct Sales', organization_level='GB'
where name in ('Radius');