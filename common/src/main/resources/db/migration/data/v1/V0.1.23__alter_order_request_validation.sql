alter table order_management.order_request_validation
    rename column time_span to requested_delivery_lead_time;

alter table order_management.order_request_validation
    add column buildability_check_lead_time bigint;