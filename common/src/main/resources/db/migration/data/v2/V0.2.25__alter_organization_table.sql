alter table order_management.organization
    add column country_id bigint;

alter table if exists order_management.organization
    add constraint organization_country_fk
        foreign key (country_id)
        references order_management.country (id) match SIMPLE
        on update no action
        on delete no action;

update order_management.organization
    set country_id = (select id from order_management.country where country_code='080')
    where organization_level = 'DE';

update order_management.organization
    set country_id = (select id from order_management.country where country_code='537')
    where organization_level = 'GB';

update order_management.organization
    set country_id = (select id from order_management.country where country_code='577')
    where organization_level = 'ES';