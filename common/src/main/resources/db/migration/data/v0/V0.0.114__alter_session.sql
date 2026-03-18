alter TABLE IF EXISTS order_management.session 
add column base_vehicle_info json;

alter TABLE IF EXISTS order_management.bulk_order_details
add column pricing_date date ;