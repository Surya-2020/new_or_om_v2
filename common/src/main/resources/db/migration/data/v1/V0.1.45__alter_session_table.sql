alter table order_management.session
    add column country_id bigint;

update order_management.session s
set country_id = (select c.id
                  from order_management.country c,
                       jsonb_array_elements(s.target_country::jsonb) as tc(country)
                  where (tc.country ->> 'countryCode') = c.country_code
                  limit 1);

alter table order_management.session
    add constraint session_country_fk
        foreign key (country_id)
            references order_management.country (id);