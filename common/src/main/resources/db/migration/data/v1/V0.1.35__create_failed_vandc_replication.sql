create table order_management.failed_vandc_replication
(
    id                 bigserial    not null,
    order_id           int8,
    commission_number  varchar(20)  not null,
    van_dc             json         not null,
    description        text         not null,
    created_by         varchar(255) not null,
    created_date       timestamp    not null,
    last_modified_by   varchar(255),
    last_modified_date timestamp    not null
);
