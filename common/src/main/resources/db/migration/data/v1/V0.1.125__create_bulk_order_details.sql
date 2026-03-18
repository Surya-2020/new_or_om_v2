create table order_management.bulk_order_details (
	
	id                         bigserial    not null,
	bulk_order_master_id       bigint       not null,
	session_id                 bigint,
	order_id                   bigint,
	portfolio_id               bigint,
	requested_delivery_date    date       ,
	paint                      varchar(255),
	codes                      jsonb not null default '[]',
	ordering_volume            int,
	target_country             varchar(255),
	comment                    varchar(255),
	external_order_id          varchar(255),
	status                     varchar(255),
    created_by                 varchar(255) not null,
    created_date               timestamp    not null,
    last_modified_by           varchar(255),
    last_modified_date         timestamp    not null,
    
     primary key (id)
);

alter table order_management.bulk_order_details
    ADD CONSTRAINT bulk_order_details_order_fk FOREIGN KEY (order_id)
    REFERENCES order_management.order (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;
   
alter table order_management.bulk_order_details
    ADD CONSTRAINT bulk_order_details_session_fk FOREIGN KEY (session_id)
    REFERENCES order_management.session (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID; 
    
alter table order_management.bulk_order_details
    ADD CONSTRAINT bulk_order_details_master_fk FOREIGN KEY (bulk_order_master_id)
    REFERENCES order_management.bulk_order_master (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID; 