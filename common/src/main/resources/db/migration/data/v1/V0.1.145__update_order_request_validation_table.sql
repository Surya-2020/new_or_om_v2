UPDATE order_management.order_request_validation orv
	SET buildability_check_lead_time = null
	FROM order_management.brand b join order_management.organization o on b.organization_id = o.id
	where orv.brand_id = b.id and o.organization_level = 'GB';