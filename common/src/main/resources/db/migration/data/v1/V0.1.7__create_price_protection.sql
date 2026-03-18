CREATE TABLE order_management.price_protection
(
    id                      bigserial not null,
    created_by              varchar(255) NOT NULL,
    created_date            timestamp NOT NULL,
    last_modified_by        varchar(255),
    last_modified_date      timestamp NOT NULL,
    active                  boolean,
    brand_id                bigint NOT NULL,
    communication_date       date,
    new_price_valid_from       date,
    price_protection_period   bigint
);

alter table if exists order_management.price_protection
    add constraint price_protection_mapping_pkey
        primary key (id);

alter table if exists order_management.price_protection
    add constraint price_protection_brand_fk
        foreign key (brand_id)
        references order_management.brand (id) match simple
        on update no action
        on delete no action;