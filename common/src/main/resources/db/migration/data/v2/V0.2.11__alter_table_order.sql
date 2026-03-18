alter table order_management.order
    rename column create_request_timestamp to sent_request_timestamp;
alter table order_management.order
    rename column creation_timestamp to creation_request_timestamp;
