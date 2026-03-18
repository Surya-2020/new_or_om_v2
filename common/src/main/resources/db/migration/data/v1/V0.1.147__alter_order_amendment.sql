alter TABLE IF EXISTS order_management.order_amendment
add column base_vehicle_price float,
add column base_vehicle_price_changed float,
add column net_vehicle_price float,
add column net_vehicle_price_changed float ,
add column discount_base_vehicle float ,
add column discount_base_vehicle_changed  float,
add column discount_equipment float,
add column discount_equipment_changed float ;

alter table if exists order_management.order
add column enable_price_info boolean;