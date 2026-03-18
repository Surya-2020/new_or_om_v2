CREATE TABLE order_management.notification
(
    id                      bigserial NOT NULL,
    brand_id                bigint NOT NULL,
    notification_type_id    bigint NOT NULL,
    reference_number        varchar(255) NOT NULL,
    source                  varchar(255) NOT NULL,
    notification_category   bigint NOT NULL,
    created_by              varchar(255) NOT NULL,
    created_date            timestamp NOT NULL,
    last_modified_by        varchar(255),
    last_modified_date      timestamp NOT NULL
);

alter table if exists order_management.notification
    add constraint notification_pkey
        primary key (id);

alter table if exists order_management.notification
    add constraint notification_brand_fk
        foreign key (brand_id)
        references order_management.brand (id) match simple
        on update no action
        on delete no action;