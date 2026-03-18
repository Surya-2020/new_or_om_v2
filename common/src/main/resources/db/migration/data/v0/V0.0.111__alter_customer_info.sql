alter table if exists order_management.customer_info
	add column stock_flag boolean,
    add column stock_flc varchar(255),
	add column stock_vehicle_usage varchar(255);
