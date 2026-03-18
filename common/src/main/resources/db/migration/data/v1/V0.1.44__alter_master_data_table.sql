alter table order_management.master_data
    add column country_id bigint;

update order_management.master_data md
set country_id = (select c.id
                  from order_management.country c,
                       jsonb_array_elements(md.target_country::jsonb) as tc(country)
                  where (tc.country ->> 'countryCode') = c.country_code
                  limit 1);

alter table order_management.master_data
    add constraint master_data_country_fk
        foreign key (country_id)
            references order_management.country (id);