CREATE TABLE order_management.optional_code_mapping
(
    id                      bigserial not null,
    created_by              varchar(255) NOT NULL,
    created_date            timestamp NOT NULL,
    last_modified_by        varchar(255),
    last_modified_date      timestamp NOT NULL,
    active                  boolean,
    brand_id                bigint NOT NULL,
    mb_optional_code        varchar(255) NOT NULL,
    bwfps_code              varchar(255) NOT NULL,
    bwfps_code_description  text,
    omitted_codes           json DEFAULT '{"codes": []}'::json,
    baumuster               varchar(255),
    related_codes           json DEFAULT '{"codes": []}'::json
);

alter table if exists order_management.optional_code_mapping
    add constraint optional_code_mapping_pkey
        primary key (id);

alter table if exists order_management.optional_code_mapping
    add constraint optional_code_mapping_brand_fk
        foreign key (brand_id)
        references order_management.brand (id) match simple
        on update no action
        on delete no action;