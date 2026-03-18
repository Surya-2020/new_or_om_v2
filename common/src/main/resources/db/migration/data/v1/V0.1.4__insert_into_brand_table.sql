insert into order_management.brand
(id, created_by, created_date, last_modified_by, last_modified_date, active,
 customer_number, name, organization_code, prebooking, target_market, afab_area_code,
 legal_name, order_lead_time, fixed_price, commission_number_range,
 commission_number_sequence, enhanced_prebooking, quantity_discount_number, sub,
 nst_prefixes, plausibility_rules)
select 8,
       'SYSTEM',
       current_timestamp,
       'SYSTEM',
       current_timestamp,
       true,
       '507301',
       'Kabe',
       'C-Outlet.GP00000101',
       false,
       'de_RM',
       507,
       'Kabe AB',
       42,
       false,
       null,
       null,
       false,
       null,
       null,
       '["R"]',
       false
where not exists (select 1
                  from order_management.brand
                  where id = 8);
