insert into order_management.order_status 
(id, created_by, created_date, last_modified_by, last_modified_date, active, code, description, external_description, color, state, external_color, level, priority) 
values (22, 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, true, '2000', 'Amendment confirmed', 'Amendment confirmed', 'GREEN', 'AMENDMENT_CONFIRMED', 'GREEN', 40, 4);


insert into order_management.order_status 
(id, created_by, created_date, last_modified_by, last_modified_date, active, code, description, external_description, color, state, external_color, level, priority) 
values (23, 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, true, '1000', 'Order Amendment request sent', 'Order Amendment request sent', 'GREY', 'AMENDMENT_REQUEST_SENT', 'GREY', 32, 1);

UPDATE  order_management.order_status set state='AMENDMENT_DECLINED' WHERE description='Amendment declined' ;

UPDATE  order_management.order_status set priority=3   where state='FACTORY_ORDER_NOT_CONFIRMED';

UPDATE  order_management.order_status set priority=5   where state='FACTORY_ORDER_CONFIRMED';

UPDATE  order_management.order_status set external_color='RED' WHERE description='Amendment declined' ;




