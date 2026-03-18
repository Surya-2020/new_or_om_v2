create table order_management.plant
(
    id           bigserial    not null,
    plant_id     varchar(20)  not null,
    name         varchar(255) not null,
    created_date timestamp    not null
);

CREATE INDEX plant_id_idx
    ON order_management.plant (plant_id);
