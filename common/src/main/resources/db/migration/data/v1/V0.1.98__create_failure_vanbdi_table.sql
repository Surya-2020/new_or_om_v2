CREATE TABLE order_management.failure_vanbdi_data  
(
  id                             bigserial NOT NULL,
  commission_number              varchar(50),
  bdi_afab_data                  json,
  description                    text,
  is_replication                 boolean,
  created_by                     varchar(255) NOT NULL,
  created_date            	     timestamp NOT NULL,
  last_modified_by        	     varchar(255),
  last_modified_date      	     timestamp NOT NULL
);
