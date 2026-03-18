alter table order_management.notification_type
add column notification_category bigint;

update order_management.notification_type set notification_category = 1 where id in (1,2,4,6,7,8,9,10,11);
update order_management.notification_type set notification_category = 2 where id in (3,12,13,14);
update order_management.notification_type set notification_category = 3 where id in (5);