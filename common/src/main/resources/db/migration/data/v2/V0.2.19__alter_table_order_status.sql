UPDATE order_management.order_status
SET external_description='New order request received'
WHERE state = 'NOT_BUILDABLE';

UPDATE order_management.order_status
SET external_description='New order request received'
WHERE state = 'INVALID_ORDER';

UPDATE order_management.order_status
SET external_description='New order request received'
WHERE state = 'CREATION_REQUEST_SENT';

UPDATE order_management.order_status
SET external_description='New order request received'
WHERE state = 'CREATED';

UPDATE order_management.order_status
SET external_description='New order request received'
WHERE state = 'FACTORY_ORDER_NOT_CONFIRMED';

UPDATE order_management.order_status
SET external_description='New order request received'
WHERE state = 'WORKBOX';

