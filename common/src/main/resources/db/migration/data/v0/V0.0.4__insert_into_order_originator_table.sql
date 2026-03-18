insert into order_management.order_originator (id, code, description, active, created_date,
                                               created_by, last_modified_date, last_modified_by)
values (1, 'Ordering API', 'Order created through external ordering API', true, current_timestamp, 'SYSTEM',
        current_timestamp, 'SYSTEM');

insert into order_management.order_originator (id, created_by, created_date, last_modified_by, last_modified_date,
                                               active, code, description)
values (2, 'SYSTEM', current_timestamp, 'SYSTEM', current_timestamp, true, 'UI',
        'Order created through UI');
