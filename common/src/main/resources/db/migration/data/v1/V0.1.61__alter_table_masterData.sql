UPDATE order_management.master_data
SET fixed_price = (
	CASE
		WHEN brand.fixed_price = TRUE THEN net_price
		ELSE NULL
	END
)
FROM order_management.brand
WHERE brand_id = brand.id;