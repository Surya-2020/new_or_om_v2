--create sequence eura_mobil_order_commission_number_sequence start 61024 maxvalue 61999;

UPDATE order_management.brand
SET commission_number_sequence = 'eura_mobil_order_commission_number_sequence',
    commission_number_range    = 61024
WHERE name = 'Eura Mobil';
