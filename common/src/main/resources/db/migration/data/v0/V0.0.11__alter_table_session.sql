alter table if exists order_management.session
    add column origin integer not null default 1;
