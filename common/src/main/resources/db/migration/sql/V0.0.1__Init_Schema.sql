create table order_management.brand
(
    id                 bigserial    not null,
    created_by         varchar(255) not null,
    created_date       timestamp    not null,
    last_modified_by   varchar(255),
    last_modified_date timestamp    not null,
    active             boolean      not null default true,
    customer_number    varchar(255) not null,
    name               varchar(255) not null,
    nst_prefix         varchar(1)   not null,
    organization_code  varchar(255) not null,
    prebooking         boolean      not null default true,
    target_market      varchar(255) not null,
    afab_area_code     integer      not null,
    legal_name         varchar(255) not null,
    order_lead_time    integer      not null,
    primary key (id)
);

create table order_management.configuration
(
    id                 bigserial    not null,
    created_by         varchar(255) not null,
    created_date       timestamp    not null,
    last_modified_by   varchar(255),
    last_modified_date timestamp    not null,
    active             boolean      not null default true,
    base_price         float,
    product_structure  varchar(255),
    option_list        json,
    vehicle_model_name varchar(255),
    model_id           bigint       not null,
    primary key (id)
);

create table order_management.contact
(
    id                 bigserial    not null,
    created_by         varchar(255) not null,
    created_date       timestamp    not null,
    last_modified_by   varchar(255),
    last_modified_date timestamp    not null,
    active             boolean      not null default true,
    city               varchar(255),
    contact_type       varchar(255),
    country            varchar(255),
    email              varchar(255),
    phone_number       varchar(255),
    name               varchar(255),
    postal_code        varchar(255),
    street_number      varchar(255),
    title              varchar(255),
    brand_id           bigint       not null,
    primary key (id)
);

create table order_management.delivery_location
(
    id                 bigserial    not null,
    created_by         varchar(255) not null,
    created_date       timestamp    not null,
    last_modified_by   varchar(255),
    last_modified_date timestamp    not null,
    active             boolean      not null default true,
    baumuster          varchar(255) not null,
    tos_key            varchar(255) not null,
    name               varchar(255) not null,
    brand_id           bigint       not null,
    primary key (id)
);

create table order_management.master_data
(
    id                    bigserial    not null,
    created_by            varchar(255) not null,
    created_date          timestamp    not null,
    last_modified_by      varchar(255),
    last_modified_date    timestamp    not null,
    active                boolean      not null default true,
    available_to_order    boolean      not null default true,
    comment               text,
    configuration_date    date,
    discount_base_vehicle float8,
    discount_equipment    float8,
    target_country        json,
    is_valid              boolean,
    last_validated_on     timestamp,
    type                  integer      not null,
    name                  varchar(255),
    valid_from            date         not null,
    valid_to              date         not null,
    brand_id              bigint       not null,
    configuration_id      bigint       not null,
    delivery_location_id  bigint,
    model_id              bigint       not null,
    primary key (id)
);

create table order_management.model
(
    id                    bigserial    not null,
    created_by            varchar(255) not null,
    created_date          timestamp    not null,
    last_modified_by      varchar(255),
    last_modified_date    timestamp    not null,
    active                boolean      not null default true,
    baumuster             varchar(255) not null,
    customer_model_name   varchar(255),
    nst                   varchar(255),
    nst_de                varchar(255),
    sales_reference_name  varchar(255),
    discount_base_vehicle float8,
    discount_equipment    float8,
    model_price           float8,
    vehicle_type_code     varchar(100),
    brand_id              bigint       not null,
    primary key (id)
);

create table order_management.order
(
    id                                       bigserial    not null,
    created_by                               varchar(255) not null,
    created_date                             timestamp    not null,
    last_modified_by                         varchar(255),
    last_modified_date                       timestamp    not null,
    active                                   boolean      not null default true,
    additional_options_price                 float        not null,
    base_vehicle_price                       float        not null,
    calculated_production_date_from          date,
    calculated_production_date_to            date,
    cancellation_date                        date,
    changeability_date                       date,
    comment                                  text,
    hinweis                                  text,
    consuming_market                         varchar(255),
    delta_weight                             float,
    discount_base_vehicle                    float8       not null,
    discount_equipment                       float8       not null,
    external_reference_number                varchar(255),
    is_valid                                 boolean,
    net_vehicle_price                        float,
    number                                   varchar(255),
    ordering_market                          varchar(255),
    planned_delivery_date                    date,
    plant_id                                 varchar(255),
    plant_name                               varchar(255),
    request                                  json         not null,
    requested_delivery_week                  integer      not null,
    total_vehicle_price                      float        not null,
    bank_status_final                        varchar(255),
    registration_certificate_number          varchar(255),
    registration_certificate_dispatch_number varchar(255),
    net_order_value                          float,
    pdi                                      date,
    delivery_date_quota                      date,
    old_delivery_date_quota                  date,
    bodybuilder_id                           varchar(255),
    bodybuilder_name                         varchar(255),
    bodybuilder_price                        float,
    bodybuilder_admin_cost                   float,
    transportation_cost                      float,
    validated_on                             date,
    vehicle_configuration                    json         not null,
    vehicle_contracts                        json         not null,
    order_old_options                        json,
    order_added_options                      json,
    order_removed_options                    json,
    vehicle_dispatch_date                    date,
    vehicle_production_end_date              date,
    vehicle_production_start_date            date,
    delivery_location_id                     bigint,
    originator_id                            bigint,
    status_id                                bigint,
    error_reason                             text,
    invoice_date                             date,
    vin                                      varchar(255),
    ibis_number                              varchar(100),
    tos_key                                  varchar(100),
    is_leasing                               boolean      not null,
    brand_id                                 bigint       not null,
    primary key (id)
);

create table order_management.order_originator
(
    id                 bigserial    not null,
    created_by         varchar(255) not null,
    created_date       timestamp    not null,
    last_modified_by   varchar(255),
    last_modified_date timestamp    not null,
    active             boolean      not null default true,
    code               varchar(255) not null,
    description        varchar(255) not null,
    primary key (id)
);

create table order_management.order_status
(
    id                   bigserial    not null,
    created_by           varchar(255) not null,
    created_date         timestamp    not null,
    last_modified_by     varchar(255),
    last_modified_date   timestamp    not null,
    active               boolean      not null default true,
    code                 varchar(255) not null,
    description          varchar(255) not null,
    external_description varchar(255) not null,
    color                varchar(255) not null,
    state                varchar(255) not null,
    primary key (id)
);

create table order_management.usr
(
    id       bigserial not null,
    login    varchar(255),
    password varchar(255),
    active   boolean   not null default true,
    brand_id bigint    not null,
    primary key (id)
);

create table order_management.afab_order_queue
(
    id       int8 generated by default as identity,
    type     int8 not null,
    order_id int8 not null,
    primary key (id)
);

create table order_management.country
(
    id                 int8 generated by default as identity,
    created_by         varchar(255) not null,
    created_date       timestamp    not null,
    last_modified_by   varchar(255),
    last_modified_date timestamp    not null,
    active             boolean      not null default true,
    country_code       varchar(100),
    country_name       varchar(100),
    primary key (id)
);

create table order_management.frame_contract
(
    id                  int8 generated by default as identity,
    created_by          varchar(255) not null,
    created_date        timestamp    not null,
    last_modified_by    varchar(255),
    last_modified_date  timestamp    not null,
    active              boolean      not null default true,
    brand_id            int8         not null,
    frame_contract_name varchar(255) not null,
    valid_from          date         not null,
    valid_to            date         not null,
    primary key (id)
);

create table order_management.ibis_number_mapping
(
    id                    int8 generated by default as identity,
    created_by            varchar(255) not null,
    created_date          timestamp    not null,
    last_modified_by      varchar(255),
    last_modified_date    timestamp    not null,
    active                boolean      not null default true,
    brand_id              int8         not null,
    baumuster             varchar(255) not null,
    nst                   varchar(255) not null,
    nst_de                varchar(255) not null,
    ibis_number           varchar(255) not null,
    valid_from            date         not null,
    valid_to              date         not null,
    maximum_vehicle_limit int4         not null,
    vehicles_left         int4         not null,
    primary key (id)
);

create table order_management.session
(
    id                    bigserial    not null,
    created_by            varchar(255) not null,
    created_date          timestamp    not null,
    last_modified_by      varchar(255),
    last_modified_date    timestamp    not null,
    active                boolean      not null default true,
    target_country        json         not null,
    options               json         not null,
    delta_weight_amount   bigint       not null,
    delta_weight_unit     varchar(255) not null,
    request_delivery_date date         not null,
    brand_id              bigint       not null,
    master_data_id        bigint,
    user_id               bigint,
    primary key (id)
);

alter table if exists order_management.brand
    add constraint brand_name_unique unique (name);

alter table if exists order_management.brand
    add constraint brand_customer_number_unique unique (customer_number);

alter table if exists order_management.order
    add constraint order_external_reference_number_unique unique (external_reference_number);

alter table if exists order_management.contact
    add constraint contact_brand_fk
        foreign key (brand_id)
            references order_management.brand;

alter table if exists order_management.delivery_location
    add constraint delivery_location_brand_fk
        foreign key (brand_id)
            references order_management.brand;

alter table if exists order_management.master_data
    add constraint master_data_brand_fk
        foreign key (brand_id)
            references order_management.brand;

alter table if exists order_management.master_data
    add constraint master_data_configuration_fk
        foreign key (configuration_id)
            references order_management.configuration;

alter table if exists order_management.master_data
    add constraint master_data_delivery_location_fk
        foreign key (delivery_location_id)
            references order_management.delivery_location;

alter table if exists order_management.master_data
    add constraint master_data_model_fk
        foreign key (model_id)
            references order_management.model;

alter table if exists order_management.master_data
    add constraint chk_type check (type in (1, 2));

alter table if exists order_management.model
    add constraint model_brand_fk
        foreign key (brand_id)
            references order_management.brand;

alter table if exists order_management.order
    add constraint order_delivery_location_fk
        foreign key (delivery_location_id)
            references order_management.delivery_location;

alter table if exists order_management.order
    add constraint order_originator_fk
        foreign key (originator_id)
            references order_management.order_originator;

alter table if exists order_management.order
    add constraint order_status_fk
        foreign key (status_id)
            references order_management.order_status;

alter table if exists order_management.configuration
    add constraint configuration_model_fk
        foreign key (model_id)
            references order_management.model;

alter table if exists order_management.usr
    add constraint usr_brand_fk
        foreign key (brand_id)
            references order_management.brand;

alter table if exists order_management.order
    add constraint order_brand_fk
        foreign key (brand_id)
            references order_management.brand;

alter table if exists frame_contract
    add constraint frame_contract_brand_fk
        foreign key (brand_id)
            references brand;

alter table if exists ibis_number_mapping
    add constraint ibis_number_mapping_brand_fk
        foreign key (brand_id)
            references brand;

alter table if exists order_management.session
    add constraint session_brand_fk
        foreign key (brand_id)
            references brand;

alter table if exists order_management.session
    add constraint session_master_data_fk
        foreign key (master_data_id)
            references master_data;

alter table if exists order_management.session
    add constraint session_usr_fk
        foreign key (user_id)
            references usr;
