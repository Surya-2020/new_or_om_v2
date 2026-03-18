create table order_management.order_confirmation_request
(
    id                           bigserial    not null,
   source_of_trigger             varchar(255),
   commission_number             varchar(255),
   afab_status                   boolean ,
   delas_status                  boolean,
   cusmes_status                 boolean,
   afab_sent_count                   integer,
   delas_sent_count                integer,
   cusmes_sent_count               integer,
   is_active                       boolean,
   error_afab                        text,
   error_delas                        text,
   error_cusmes                      text,
   delas_response_date                date,
   cusmes_response_date                date,
   order_id                       bigint       not null,
   brand_id                       bigint       not null,
    created_by                varchar(255) not null,
    created_date              timestamp    not null,
    last_modified_by          varchar(255),
    last_modified_date        timestamp    not null,
    primary key (id)
);

alter table order_management.order_confirmation_request
    ADD CONSTRAINT order_confirmation_order_fk FOREIGN KEY (order_id)
    REFERENCES order_management.order (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;
    
alter table if exists order_management.order_confirmation_request
    ADD CONSTRAINT order_confirmation_brand_fk FOREIGN KEY (brand_id)
    REFERENCES order_management.brand (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;

