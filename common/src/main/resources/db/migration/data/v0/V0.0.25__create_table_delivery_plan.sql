create table order_management.delivery_plan
(
    id                        bigserial    not null,
    status                    varchar(255),
    year                      integer      not null,
    saved_date                date,
    submitted_date            date,
    approval_date             date,
    type                      varchar(255),
    comment                   text,
    vehicle_request           json         not null,
    new_sales_types_available boolean      not null default false,
    brand_id                  bigint       not null,
    created_by                varchar(255) not null,
    created_date              timestamp    not null,
    last_modified_by          varchar(255),
    last_modified_date        timestamp    not null,
    primary key (id)
);

alter table if exists order_management.delivery_plan
    add constraint delivery_plan_brand_fk
        foreign key (brand_id)
            references brand;