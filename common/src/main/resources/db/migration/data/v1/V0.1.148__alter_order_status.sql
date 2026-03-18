insert into order_management.order_status 
(id, created_by, created_date, last_modified_by, last_modified_date, active, code, description, external_description, color, state, external_color, level, priority) 
values (25, 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, true, '1000', 'Order request sent', 'New order request received', 'GREY', 'ORDER_REQUEST_SENT', 'GREY', 30, 4);

UPDATE  order_management.order_status set priority=3   where state='CREATED';

UPDATE  order_management.order_status set priority=2 , level=30   where state='AMENDMENT_REQUEST_SENT';

alter table if exists order_management.order
add column is_version_mismatch_processed boolean;