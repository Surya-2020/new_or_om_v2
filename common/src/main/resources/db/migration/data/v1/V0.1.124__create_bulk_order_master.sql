create table order_management.bulk_order_master (
	
	id                          bigserial    not null,
	brand_id                    bigint       not null,
	language                    varchar(255),
    created_by                  varchar(255) not null,
    created_date                timestamp    not null,
    last_modified_by            varchar(255),
    last_modified_date          timestamp    not null,
    
     primary key (id)
);

alter table if exists order_management.bulk_order_master
    add constraint bulk_order_master_brand_fk
        foreign key (brand_id)
        references order_management.brand (id) match simple
        on update no action
        on delete no action;