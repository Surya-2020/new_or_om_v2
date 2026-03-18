create sequence kabe_order_commission_number_sequence start 30000 maxvalue 39999;
create sequence tremonia_order_commission_number_sequence start 80446 maxvalue 81999;

UPDATE order_management.brand
SET commission_number_sequence = 'kabe_order_commission_number_sequence',
    commission_number_range    = 30000
WHERE name = 'Kabe';

UPDATE order_management.brand
SET commission_number_sequence = 'tremonia_order_commission_number_sequence',
    commission_number_range    = 80446
WHERE name = 'Tremonia';
