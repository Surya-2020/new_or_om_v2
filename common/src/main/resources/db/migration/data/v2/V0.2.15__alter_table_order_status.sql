UPDATE order_management.order_status
SET external_description='New order request received'
WHERE state = 'VALIDATION_FAILED';

UPDATE order_management.order_status
SET description         ='Order creation request sent',
    external_description='Order creation request sent'
WHERE state = 'CREATION_REQUEST_SENT';

UPDATE order_management.order_status
SET external_description='Order creation request sent'
WHERE state = 'WORKBOX';

UPDATE order_management.order_status
SET external_description='Order creation request sent'
WHERE state = 'FACTORY_ORDER_NOT_CONFIRMED';

UPDATE order_management.order_status
SET external_description='Order creation request sent'
WHERE state = 'CREATED';


