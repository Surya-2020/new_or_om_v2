alter table order_management.contingency_data
    alter column valid_from type varchar(255) using valid_from::varchar;

alter table order_management.contingency_data
    alter column valid_to type varchar(255) using valid_to::varchar;