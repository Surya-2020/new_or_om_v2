INSERT INTO order_management.brand_additional_order_info (created_by, created_date,
	last_modified_by, last_modified_date, brand_id, order_transmission)
SELECT 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, b.id,
json_build_object(
'automatedTransmission', false,
'companyName', '',
'isPortfolioModelName', false,
'poBox', '',
'street', '',
'postCode', '',
'city', '',
'country',  '{}'::json,
'bbUse',  '{}'::json,
'quantityDiscountNumber', '',
'stockCode', '{}'::json,
'indicationOfDeliveryDate',  '{}'::json,
'registrationCertControl', '{}'::json,
'registrationCertRecipient', ''
)
FROM order_management.brand b
WHERE b.name = 'Adria';