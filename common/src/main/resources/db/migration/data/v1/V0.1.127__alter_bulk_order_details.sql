alter table order_management.bulk_order_details
    drop column portfolio_id;

alter table order_management.bulk_order_details
    drop column target_country;

alter table order_management.bulk_order_details
    add column portfolio_id bigint not null;

alter table order_management.bulk_order_details
    add column country_id bigint not null;

alter table order_management.bulk_order_details
    add column external_order_ids jsonb not null default '[]';

alter table order_management.bulk_order_details
    add column error_msg varchar(255);

alter table order_management.bulk_order_details
    add constraint bulk_order_details_master_data_fk foreign key (portfolio_id)
    references order_management.master_data (id) match simple
    on update no action
    on delete no action
    not valid;

alter table order_management.bulk_order_details
    add constraint bulk_order_details_country_fk foreign key (country_id)
    references order_management.country (id) match simple
    on update no action
    on delete no action
    not valid;