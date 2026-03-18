alter table order_management.user_notification
add column module varchar(255);

update order_management.user_notification set module = 'INT';