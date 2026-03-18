alter table order_management.delivery_location
    drop constraint if exists
        baumuster_min_length;

alter table order_management.delivery_location
    add constraint baumuster_min_length check (length(baumuster) = 4);
