CREATE TABLE order_management.system_status
(
    id                      bigserial NOT NULL,
    created_by              varchar(255) NOT NULL,
    created_date            timestamp NOT NULL,
    last_modified_by        varchar(255) NOT NULL,
    last_modified_date      timestamp NOT NULL,
    module_name             varchar(255) NOT NULL,
    feature_name            varchar(255) NOT NULL,
    is_available            boolean NOT NULL,
    error_message           varchar(255) NOT NULL,
    primary key (id)

);

insert into order_management.system_status (created_by, created_date, last_modified_by, last_modified_date, module_name, feature_name, is_available, error_message)
values ('SYSTEM', now(), 'SYSTEM', now(), 'PUBLIC', 'ORDER_PLACEMENT', true, 'Due to downstream system maintenance, order placement is currently not possible')