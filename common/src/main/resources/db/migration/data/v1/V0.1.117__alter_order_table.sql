alter table order_management.order
    rename column sent_request_timestamp to transfer_request_timestamp;
alter table order_management.order
    rename column creation_request_timestamp to transfer_timestamp;
