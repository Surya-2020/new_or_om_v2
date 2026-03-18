alter TABLE IF EXISTS order_management.brand
 add column IF NOT EXISTS pricing_date varchar(255);

UPDATE  order_management.brand
set pricing_date='ORDER_DATE'
WHERE name in ('Hymer', 'BWFPS');

UPDATE  order_management.brand
set pricing_date='REQUESTED_DELIVERY_DATE'
WHERE name not in ('Hymer', 'BWFPS');
