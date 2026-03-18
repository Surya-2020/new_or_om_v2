alter table order_management.master_data
    add column parent_id bigint,
    add constraint master_data_parent_fk
        foreign key (parent_id)
            references order_management.master_data (id);