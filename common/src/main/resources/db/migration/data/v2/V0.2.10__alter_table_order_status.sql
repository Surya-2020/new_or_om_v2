UPDATE order_management.order_status
SET external_color='ORANGE'
WHERE state = 'NEW_DEAL_REQUIRED';
UPDATE order_management.order_status
SET external_color='RED'
WHERE state = 'VALIDATION_FAILED';
