alter table if exists order_management.bulk_order_master
    add column is_buildability_notification_sent  boolean;
    
alter table if exists order_management.bulk_order_master
    add column is_order_notification_sent  boolean;