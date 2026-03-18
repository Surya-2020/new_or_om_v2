CREATE TABLE IF NOT EXISTS order_management.order_confirmation_status
(
    id bigserial NOT NULL,
    confirmation_status character varying(255),
    created_by              varchar(255) NOT NULL,
    created_date            timestamp NOT NULL,
    last_modified_by        varchar(255),
    last_modified_date      timestamp NOT NULL,
    CONSTRAINT order_confirmation_status_pkey PRIMARY KEY (id)
);

insert into order_management.order_confirmation_status
values(1, 'Not send to customer','SYSTEM', current_timestamp, 'SYSTEM', current_timestamp),
(2 ,'Request sent','SYSTEM', current_timestamp, 'SYSTEM', current_timestamp),
(3, 'Failed (AFAB)','SYSTEM', current_timestamp, 'SYSTEM', current_timestamp),
(4, 'Failed (Delas)','SYSTEM', current_timestamp, 'SYSTEM', current_timestamp),
(5 ,'Failed (CusMes)','SYSTEM', current_timestamp, 'SYSTEM', current_timestamp),
(6 ,'Failed (CusMes) – Wrong E-Mail ID','SYSTEM', current_timestamp, 'SYSTEM', current_timestamp),
(7 ,'Sent to Customer','SYSTEM', current_timestamp, 'SYSTEM', current_timestamp);

alter table order_management.order
add column order_confirmation_status_id BIGINT;

ALTER TABLE order_management.order
ADD CONSTRAINT order_confirmation_status_fk
FOREIGN KEY (order_confirmation_status_id)
REFERENCES order_management.order_confirmation_status(id) match simple
on update no action
on delete no action;