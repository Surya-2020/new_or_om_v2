create table order_management.order_amendment_session(
	
	 id                   bigserial    not null,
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
    order_id              bigint       not null,
    brand_id              bigint       not null,
    master_data_id        bigint,
    user_id               bigint,
    baumuster             varchar(255) not null,
    nst varchar(255) not null,
    data_language varchar(255) not null,
    type_restrictions jsonb not null default '[]',
    configuration_date date not null,
    range varchar(255),
    sales_reference_name varchar(255) not null,
    base_vehicle_price float8,
    net_vehicle_price float8,
    total_vehicle_price float8,
    additional_options_price float8,
    country_id bigint,
    vehicle_id  varchar,
    online_code varchar(100),
    origin integer not null default 1,
    
    primary key (id)
);

alter table if exists order_management.order_amendment_session
    ADD CONSTRAINT order_amendment_session_brand_fk FOREIGN KEY (brand_id)
    REFERENCES order_management.brand (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;

alter table if exists order_management.order_amendment_session
    ADD CONSTRAINT order_amendment_session_master_data_fk FOREIGN KEY (master_data_id)
    REFERENCES order_management.master_data (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;
   

alter table if exists order_management.order_amendment_session
    ADD CONSTRAINT order_amendment_session_usr_fk FOREIGN KEY (user_id)
    REFERENCES order_management.usr (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;
    
alter table order_management.order_amendment_session
    ADD CONSTRAINT order_amendment_session_country_fk FOREIGN KEY (country_id)
    REFERENCES order_management.country (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;
    
alter table order_management.order_amendment_session
    ADD CONSTRAINT order_amendment_session_order_fk FOREIGN KEY (order_id)
    REFERENCES order_management.order (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;
 