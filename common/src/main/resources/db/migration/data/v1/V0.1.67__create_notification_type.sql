CREATE TABLE order_management.notification_type
(
    id                      bigserial not null,
    name                    varchar(255) NOT NULL,
    section                 varchar(255) NOT NULL,
    created_by              varchar(255) NOT NULL,
    created_date            timestamp NOT NULL,
    last_modified_by        varchar(255),
    last_modified_date      timestamp NOT NULL
);