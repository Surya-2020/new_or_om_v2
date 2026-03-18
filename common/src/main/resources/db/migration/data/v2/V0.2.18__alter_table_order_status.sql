UPDATE order_management.order_status
SET description='Order created'
WHERE state = 'CREATED';
UPDATE order_management.order_status
SET description='Transmission failed'
WHERE state = 'TRANSMISSION_FAILED';
