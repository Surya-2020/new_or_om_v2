ALTER TABLE IF EXISTS order_management.vandc_data
    ADD column workbox                       varchar(20),
    ADD column booking                       varchar(20),
    ADD column return_code                   varchar(20),
    ADD column version_number                varchar(20),
    ADD column confirmed_production_month    varchar(20),
    ADD column language_code                 varchar(20),
    ADD column customer_number               varchar(20),
    ADD column consuming_market              varchar(20),
    ADD column dispositive_equals_productive varchar(20),
    ADD column next_available_handover_date  varchar(20),
    ADD column source                        varchar(20);
