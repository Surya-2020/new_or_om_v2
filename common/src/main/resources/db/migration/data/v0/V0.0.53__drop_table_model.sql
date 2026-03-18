alter table if exists order_management.master_data
    drop column model_id;

alter table if exists order_management.configuration
    drop column model_id;

drop table if exists order_management.model;