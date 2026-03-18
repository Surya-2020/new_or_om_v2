alter table if exists order_management.order
    add column number_last_modified_date timestamp;
alter table if exists order_management.order
    add column internal_comment_last_modified_date timestamp;
