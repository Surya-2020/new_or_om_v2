CREATE TABLE order_management.cesar_replication_failure
(
  id                             bigserial NOT NULL,
  commission_number              varchar(50),
  customer_order_number          varchar(50),
  cesar_replication_data         json,
  description                    text,
  created_by                     varchar(255) NOT NULL,
  created_date            	     timestamp NOT NULL,
  last_modified_by        	     varchar(255),
  last_modified_date      	     timestamp NOT NULL
);