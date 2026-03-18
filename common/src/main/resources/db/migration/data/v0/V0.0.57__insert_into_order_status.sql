INSERT INTO order_management.order_status (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                           code, description, external_description, color, state, external_color)
VALUES (15, 'SYSTEM', current_timestamp, 'SYSTEM', current_timestamp, true, '9100',
        'Invalid order', 'Invalid order', 'RED', 'RED_INVALID_ORDER', 'RED');
