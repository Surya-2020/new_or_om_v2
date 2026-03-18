alter table order_management.order
    alter column order_added_options type jsonb using order_added_options::jsonb;

alter table order_management.order
    alter column order_removed_options type jsonb using order_removed_options::jsonb;

create or replace function jsonb_array_element_exists(jsonb_array jsonb, element_key text, search_value text)
    returns boolean as $$
declare
    item jsonb;
begin
    for item in select * from jsonb_array_elements(jsonb_array)
        loop
            if lower(item ->> element_key) like lower(search_value) then
                return true;
            end if;
        end loop;
    return false;
end;
$$ language plpgsql;
