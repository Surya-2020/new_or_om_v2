alter table order_management.order
    add column create_request_timestamp timestamp,
    add column creation_timestamp       timestamp,
    add column replication_timestamp    timestamp;
