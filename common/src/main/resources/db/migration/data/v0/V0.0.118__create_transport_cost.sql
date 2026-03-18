create table order_management.transportation_cost (
	
	id                          bigserial    not null,
	brand_id                    bigint       not null,
    range                       varchar(255) unique not null,
    transportation_cost         float,
    active                      boolean default true,
    created_by                  varchar(255) not null,
    created_date                timestamp    not null,
    last_modified_by            varchar(255),
    last_modified_date          timestamp    not null,
    
     primary key (id)
);

alter table if exists order_management.transportation_cost
    ADD CONSTRAINT transportation_cost_brand_fk FOREIGN KEY (brand_id)
    REFERENCES order_management.brand (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;