UPDATE order_management.brand
	SET
	last_modified_by = 'SYSTEM',
	last_modified_date = current_timestamp,
	nst_prefixes = '["O"]',
	commission_number_range = '30000',
	fixed_price = false
WHERE name = 'MBAM';