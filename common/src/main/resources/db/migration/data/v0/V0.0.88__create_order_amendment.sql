create table order_management.order_amendment (
	
	id                          bigserial    not null,
	amendment_session_id        bigint       not null,
	order_id                    bigint       not null,
	baumuster                   varchar(255)  not null,
	nst                         varchar(255)  not null,
	external_order_Id           varchar(255)  not null,
	delta_weight                float        not null,
	initial_configuration       json ,
	vehicle_configuration       json          not null,
	baumuster_changed           varchar(255),
	nst_changed                 varchar(255),
	external_order_id_changed   varchar(255) ,  
	deltaweight_changed         float ,
	amended_configuration       json ,
	amendment_type              bigint  ,
	send_to_afab                boolean default false ,
	amendment_active            boolean  ,
	version                     bigint not null ,
    created_by                  varchar(255) not null,
    created_date                timestamp    not null,
    last_modified_by            varchar(255),
    last_modified_date          timestamp    not null,
    
     primary key (id)
);

alter table order_management.order_amendment
    ADD CONSTRAINT order_amendment_order_fk FOREIGN KEY (order_id)
    REFERENCES order_management.order (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;
   
alter table order_management.order_amendment
    ADD CONSTRAINT order_amendment_session_fk FOREIGN KEY (amendment_session_id)
    REFERENCES order_management.order_amendment_session (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID; 
