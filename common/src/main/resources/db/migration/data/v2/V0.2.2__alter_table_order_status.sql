UPDATE order_management.order_status
SET state='NEW_ORDER_REQUEST_RECEIVED',
    level=10,
    priority=4
WHERE state = 'GREY_NEW_ORDER';
UPDATE order_management.order_status
SET state='DELIVERY_DATE_CHANGED',
    level=50,
    priority=4
WHERE state = 'ORANGE_DELIVERY_DATE_CHANGED';
UPDATE order_management.order_status
SET state='INVOICE_SENT',
    level=60,
    priority=1
WHERE state = 'BLUE_INVOICE_SENT';
UPDATE order_management.order_status
SET state='PRODUCTION_COMPLETED',
    level=60,
    priority=3
WHERE state = 'VIOLET_PRODUCTION_COMPLETED';
UPDATE order_management.order_status
SET state='CREATED',
    level=30,
    priority=1
WHERE state = 'DARKGREY_CREATED_IN_AFAB';
UPDATE order_management.order_status
SET state='WORKBOX',
    level=40,
    priority=1
WHERE state = 'RED_WORKBOX';
UPDATE order_management.order_status
SET state='FACTORY_ORDER_NOT_CONFIRMED',
    level=40,
    priority=2
WHERE state = 'RED_FACTORY_ORDER_NOT_CONFIRMED';
UPDATE order_management.order_status
SET state='NOT_BUILDABLE',
    level=10,
    priority=3
WHERE state = 'RED_NOT_BUILDABLE';
UPDATE order_management.order_status
SET state='VEHICLE_IN_PRODUCTION',
    level=60,
    priority=4
WHERE state = 'VIOLET_VEHICLE_IN_PRODUCTION';
UPDATE order_management.order_status
SET state='FACTORY_ORDER_CONFIRMED',
    level=40,
    priority=3
WHERE state = 'GREEN_FACTORY_ORDER_CONFIRMED';
UPDATE order_management.order_status
SET state='CONFIG_CHANGED',
    level=50,
    priority=2
WHERE state = 'ORANGE_CONFIG_CHANGED';
UPDATE order_management.order_status
SET state='CREATION_REQUEST_SENT',
    level=20,
    priority=1
WHERE state = 'EARLGREY_ORDER_SENT_TO_AFAB';
UPDATE order_management.order_status
SET state='INVALID_ORDER',
    level=10,
    priority=2
WHERE state = 'RED_INVALID_ORDER';
UPDATE order_management.order_status
SET state='TRANSMISSION_FAILED',
    level=30,
    priority=1
WHERE state = 'RED_AFAB_TRANSMISSION_FAILED';
UPDATE order_management.order_status
SET state='VEHICLE_DISPATCHED',
    level=60,
    priority=2
WHERE state = 'VIOLET_VEHICLE_DISPATCHED';
UPDATE order_management.order_status
SET state='GC_PENDING',
    level=10,
    priority=1
WHERE state = 'YELLOW_GC_PENDING';
