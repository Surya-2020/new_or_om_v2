CREATE TABLE order_management.order_request_validation
(
    id                      bigserial not null,
    created_by              varchar(255) NOT NULL,
    created_date            timestamp NOT NULL,
    last_modified_by        varchar(255),
    last_modified_date      timestamp NOT NULL,
    brand_id                bigint NOT NULL,
    range                   varchar(255),
    time_span               bigint
);

alter table if exists order_management.order_request_validation
    add constraint order_request_validation_pkey
        primary key (id);

alter table if exists order_management.order_request_validation
    add constraint order_request_validation_brand_fk
        foreign key (brand_id)
        references order_management.brand (id) match simple
        on update no action
        on delete no action;