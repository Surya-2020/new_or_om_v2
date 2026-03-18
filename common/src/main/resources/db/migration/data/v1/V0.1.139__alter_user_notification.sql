alter table if exists order_management.user_notification
    add column unique_id bigint;
    
update order_management.notification_type 
set notification_category=4
where id=24;

update order_management.notification_type 
set notification_category=4
where id=23;