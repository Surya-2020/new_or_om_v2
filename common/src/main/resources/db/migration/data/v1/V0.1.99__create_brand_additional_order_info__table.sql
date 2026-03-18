DROP TABLE IF EXISTS order_management.brand_additional_info;

CREATE TABLE IF NOT EXISTS order_management.brand_additional_order_info
(
    id                      bigserial not null,
    created_by              varchar(255) NOT NULL,
    created_date            timestamp NOT NULL,
    last_modified_by        varchar(255) NOT NULL,
    last_modified_date      timestamp NOT NULL,
    brand_id                bigint UNIQUE NOT NULL,
	order_transmission 		json,
	primary key (id)
);

ALTER TABLE IF EXISTS order_management.brand_additional_order_info
    ADD CONSTRAINT brand_additional_order_info_brand_fk FOREIGN KEY (brand_id)
    REFERENCES order_management.brand (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;

CREATE TABLE IF NOT EXISTS order_management.order_country_info
(
    id                      bigserial not null,
    created_by              varchar(255) NOT NULL,
    created_date            timestamp NOT NULL,
    last_modified_by        varchar(255) NOT NULL,
    last_modified_date      timestamp NOT NULL,
	language_code 			varchar(255) NOT NULL,
	code 					varchar(255) NOT NULL,
	name      				varchar(255) NOT NULL,
	primary key (id)
);

CREATE TABLE IF NOT EXISTS order_management.order_customer_info
(
    id                      bigserial not null,
    created_by              varchar(255) NOT NULL,
    created_date            timestamp NOT NULL,
    last_modified_by        varchar(255) NOT NULL,
    last_modified_date      timestamp NOT NULL,
	language_code 			varchar(255) NOT NULL,
	bb_use 					varchar(255) NOT NULL,
	name      				varchar(255) NOT NULL,
	primary key (id)
);

CREATE TABLE IF NOT EXISTS order_management.order_commercial_info
(
    id                      bigserial not null,
    created_by              varchar(255) NOT NULL,
    created_date            timestamp NOT NULL,
    last_modified_by        varchar(255) NOT NULL,
    last_modified_date      timestamp NOT NULL,
	language_code 			varchar(255) NOT NULL,
	stock_code 				varchar(255) NOT NULL,
	name      				varchar(255) NOT NULL,
	primary key (id)
);

CREATE TABLE IF NOT EXISTS order_management.order_final_dispatch_info
(
    id                      bigserial not null,
    created_by              varchar(255) NOT NULL,
    created_date            timestamp NOT NULL,
    last_modified_by        varchar(255) NOT NULL,
    last_modified_date      timestamp NOT NULL,
	language_code 			varchar(255) NOT NULL,
	code 					varchar(255) NOT NULL,
	name      				varchar(255) NOT NULL,
	primary key (id)
);

CREATE TABLE IF NOT EXISTS order_management.order_indication_of_delivery_date
(
    id                      bigserial not null,
    created_by              varchar(255) NOT NULL,
    created_date            timestamp NOT NULL,
    last_modified_by        varchar(255) NOT NULL,
    last_modified_date      timestamp NOT NULL,
	language_code 			varchar(255) NOT NULL,
	code 					varchar(255) NOT NULL,
	name      				varchar(255) NOT NULL,
	primary key (id)
);
