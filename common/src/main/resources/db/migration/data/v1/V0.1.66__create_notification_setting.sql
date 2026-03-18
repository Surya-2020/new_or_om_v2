CREATE TABLE order_management.notification_setting
(
    id                      bigserial not null,
    brand_id                bigint NOT NULL,
    user_id                 varchar(255) NOT NULL,
    notification_type_id    bigint NOT NULL,
    module                  varchar(255) NOT NULL,
    created_by              varchar(255) NOT NULL,
    created_date            timestamp NOT NULL,
    last_modified_by        varchar(255),
    last_modified_date      timestamp NOT NULL
);

alter table if exists order_management.notification_setting
    add constraint notification_setting_pkey
        primary key (id);

alter table if exists order_management.notification_setting
    add constraint notification_setting_brand_fk
        foreign key (brand_id)
        references order_management.brand (id) match simple
        on update no action
        on delete no action;