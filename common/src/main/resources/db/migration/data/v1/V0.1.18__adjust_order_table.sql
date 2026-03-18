alter table order_management.order
    add column planned_delivery_date_incl_leadtime date,
    add column belnr bigint,
    drop column bodybuilder_admin_cost,
    drop column bodybuilder_id,
    drop column bodybuilder_name,
    drop column bodybuilder_price;



