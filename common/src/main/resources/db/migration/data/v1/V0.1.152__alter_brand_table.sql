alter TABLE IF EXISTS order_management.brand
    add column transfer_path varchar(255);

-- Update brands with VAN_BDI transfer path
UPDATE order_management.brand
SET transfer_path = 'VAN_BDI'
WHERE name IN ('Eura Mobil', 'Hymer', 'Kabe', 'Knaus', 'Adria', 'Carthago',
               'Frankia', 'Bürstner', 'Niesmann Bischoff', 'Westfalia', 'Pössl');

-- Update brands with CESAR transfer path
UPDATE order_management.brand
SET transfer_path = 'CESAR'
WHERE name IN ('Global', 'Radius', 'Amazon', 'Enterprise', 'Arnold Clark',
               'Northgate', 'DawsonGroup', 'Sixt_UK', 'Bofrost');

-- Update brands with RPA transfer path
UPDATE order_management.brand
SET transfer_path = 'RPA'
WHERE name IN ('BWFPS', 'MBAM', 'Sixt', 'Tremonia');