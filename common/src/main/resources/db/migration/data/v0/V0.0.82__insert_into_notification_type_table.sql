insert into order_management.notification_type (id, name, section, created_by, created_date, last_modified_by, last_modified_date, notification_category)
values (15, 'New deal required', 'SOD', 'SYSTEM', now(), 'SYSTEM', now(), 2),
       (16, 'New order request received, GC # pending', 'SOD', 'SYSTEM', now(), 'SYSTEM', now(), 2),
       (17, 'Order validation failed', 'SOD', 'SYSTEM', now(), 'SYSTEM', now(), 2),
       (18, 'Workbox', 'SOD', 'SYSTEM', now(), 'SYSTEM', now(), 2),
       (19, 'Factory order not confirmed', 'SOD', 'SYSTEM', now(), 'SYSTEM', now(), 2);