insert into order_management.order_status 
(id, created_by, created_date, last_modified_by, last_modified_date, active, code, description, external_description, color, state, external_color, level, priority) 
values (21, 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, true, '1000', 'Amendment Declined', 'Amendment Declined', 'RED', 'AMMENDMENT_DECLINED', 'GREY', 40, 2);


insert into order_management.notification_type (id, name, section, created_by, created_date, last_modified_by, last_modified_date, notification_category)
values (20, 'Amendment Declined', 'OA', 'SYSTEM', now(), 'SYSTEM', now(), 2),
       (21, 'Type Change Freeze Point', 'OA', 'SYSTEM', now(), 'SYSTEM', now(), 2),
       (22, 'Configuration Freeze Point', 'OA', 'SYSTEM', now(), 'SYSTEM', now(), 2);	