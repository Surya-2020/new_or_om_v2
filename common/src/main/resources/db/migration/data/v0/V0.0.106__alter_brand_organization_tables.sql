insert into order_management.organization
(id, organization_level, selling_organization_level, policy_url, created_by, created_date, last_modified_by, last_modified_date)
values (3, 'ES', 'MOC Rental', 'https://www.mercedes-benz.es/passengercars/content-pool/tool-pages/legal/copyright.html', 'SYSTEM', current_timestamp, 'SYSTEM', current_timestamp);

insert into order_management.brand
(created_by, created_date, last_modified_by, last_modified_date, active, customer_number, name, organization_code, prebooking, target_market, afab_area_code, legal_name, order_lead_time, fixed_price, commission_number_range, commission_number_sequence, enhanced_prebooking, quantity_discount_number, sub, nst_prefixes, plausibility_rules, plan_delivery_lead_time_week, matrix_fleet_code, organization_id)
values ('SYSTEM', current_timestamp, 'SYSTEM', current_timestamp, true, '777501628', 'Bofrost', 'C-Outlet.INT0000I5W', true, 'es_ES', 0, 'Bofrost S.A', 0, false, null, null, false, null, null, '["E"]'::jsonb, false, 0, null, 3);

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_name='brand'
        AND column_name='pricing_date'
    ) THEN
        UPDATE order_management.brand
        SET pricing_date = 'REQUESTED_DELIVERY_DATE'
		WHERE organization_id=3;
    END IF;
END $$;