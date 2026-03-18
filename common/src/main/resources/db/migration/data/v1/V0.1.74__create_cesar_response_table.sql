CREATE TABLE order_management.cesar_response_data 
(
    id                      	 bigserial NOT NULL,
    system_id                    varchar(50),
    country_plant                varchar(50),
    order_info                   json,
    created_by                   varchar(255) NOT NULL,
	created_date            	 timestamp NOT NULL,
    last_modified_by        	 varchar(255),
    last_modified_date      	 timestamp NOT NULL

); 

alter table if exists order_management.cesar_response_data
    add constraint om_cesar_response_data_pk
        primary key (id);