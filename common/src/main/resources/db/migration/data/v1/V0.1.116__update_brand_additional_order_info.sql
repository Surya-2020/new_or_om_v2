TRUNCATE TABLE order_management.brand_additional_order_info;

INSERT INTO order_management.brand_additional_order_info (created_by, created_date,
	last_modified_by, last_modified_date, brand_id, order_transmission)
SELECT 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, b.id,
json_build_object(
'automatedTransmission', false,
'companyName', 'Tremonia Mobility GmbH',
'isPortfolioModelName', false,
'poBox', '',
'street', 'Niedersachsenweg 20',
'postCode', '44309',
'city', 'Dortmund',
'country', json_build_object(
             'code', 'D',
             'name', 'DEUTSCHLAND',
             'displayName', 'D (DEUTSCHLAND)'
           ),
'bbUse', json_build_object(
           'bbUse', 'F',
           'name', 'Fremdverwendung',
           'displayName', 'F (Fremdverwendung)'
         ),
'quantityDiscountNumber', 'VED51800',
'stockCode', '{}'::json,
'indicationOfDeliveryDate', json_build_object(
                              'code', '4',
                              'name', 'LIEFERTERMIN WIRD MIT 2 MONATEN ANGEGEBEN',
                              'displayName', '4 (LIEFERTERMIN WIRD MIT 2 MONATEN ANGEGEBEN)'
                            ),
'registrationCertControl', '{}'::json,
'registrationCertRecipient', ''
)
FROM order_management.brand b
WHERE b.name = 'Tremonia';


INSERT INTO order_management.brand_additional_order_info (created_by, created_date,
	last_modified_by, last_modified_date, brand_id, order_transmission)
SELECT 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, b.id,
json_build_object(
'automatedTransmission', false,
'companyName', 'Kabe Husvagnar AB',
'isPortfolioModelName', false,
'poBox', '',
'street', 'Jönköpingsvägen 21',
'postCode', '56106',
'city', 'Tenhult',
'country', json_build_object(
             'code', 'S',
             'name', 'SCHWEDEN',
             'displayName', 'S (SCHWEDEN)'
           ),
'bbUse', '{}'::json,
'quantityDiscountNumber', '',
'stockCode', json_build_object(
               'stockCode', '01',
               'name', 'KUNDENFAHRZEUG - CUSTOMER VEHICLE',
               'displayName', '01 (KUNDENFAHRZEUG - CUSTOMER VEHICLE)'
             ),
'indicationOfDeliveryDate', '{}'::json,
'registrationCertControl', json_build_object(
                             'code', '02',
                             'name', 'Versand an ABH und sonstige Empfänger',
                             'displayName', '02 (Versand an ABH und sonstige Empfänger)'
                           ),
'registrationCertRecipient', 'KB569X'
)
FROM order_management.brand b
WHERE b.name = 'Kabe';

INSERT INTO order_management.brand_additional_order_info (created_by, created_date,
	last_modified_by, last_modified_date, brand_id, order_transmission)
SELECT 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, b.id,
json_build_object(
'automatedTransmission', false,
'companyName', 'Eura Mobil GmbH',
'isPortfolioModelName', false,
'poBox', '',
'street', 'Kreuznacher Str. 78',
'postCode', '55576',
'city', 'Sprendlingen',
'country', json_build_object(
                        'code', 'D',
                        'name', 'DEUTSCHLAND',
                        'displayName', 'D (DEUTSCHLAND)'
                      ),
'bbUse', '{}'::json,
'quantityDiscountNumber', '',
'stockCode', json_build_object(
               'stockCode', '01',
               'name', 'KUNDENFAHRZEUG - CUSTOMER VEHICLE',
               'displayName', '01 (KUNDENFAHRZEUG - CUSTOMER VEHICLE)'
             ),
'indicationOfDeliveryDate', '{}'::json,
'registrationCertControl', json_build_object(
                             'code', '02',
                             'name', 'Versand an ABH und sonstige Empfänger',
                             'displayName', '02 (Versand an ABH und sonstige Empfänger)'
                           ),
'registrationCertRecipient', 'AHE500'
)
FROM order_management.brand b
WHERE b.name = 'Eura Mobil';

INSERT INTO order_management.brand_additional_order_info (created_by, created_date,
	last_modified_by, last_modified_date, brand_id, order_transmission)
SELECT 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, b.id,
json_build_object(
'automatedTransmission', false,
'companyName', 'Hymer GmbH & Co. KG',
'isPortfolioModelName', false,
'poBox', '',
'street', 'Holzstr. 19',
'postCode', '88339',
'city', 'Bad Waldsee',
'country', json_build_object(
                        'code', 'D',
                        'name', 'DEUTSCHLAND',
                        'displayName', 'D (DEUTSCHLAND)'
                      ),
'bbUse', '{}'::json,
'quantityDiscountNumber', '',
'stockCode', json_build_object(
               'stockCode', '01',
               'name', 'KUNDENFAHRZEUG - CUSTOMER VEHICLE',
               'displayName', '01 (KUNDENFAHRZEUG - CUSTOMER VEHICLE)'
             ),
'indicationOfDeliveryDate', '{}'::json,
'registrationCertControl', json_build_object(
                             'code', '01',
                             'name', 'Absatzmittler',
                             'displayName', '01 (Absatzmittler)'
                           ),
'registrationCertRecipient', '419100'
)
FROM order_management.brand b
WHERE b.name = 'Hymer';

INSERT INTO order_management.brand_additional_order_info (created_by, created_date,
	last_modified_by, last_modified_date, brand_id, order_transmission)
SELECT 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, b.id,
json_build_object(
'automatedTransmission', false,
'companyName', 'Knaus Tabbert AG',
'isPortfolioModelName', false,
'poBox', '',
'street', 'Helmut-Knaus-Strasse 1',
'postCode', '94118',
'city', 'Jandelsbrunn',
'country', json_build_object(
                        'code', 'D',
                        'name', 'DEUTSCHLAND',
                        'displayName', 'D (DEUTSCHLAND)'
                      ),
'bbUse', '{}'::json,
'quantityDiscountNumber', '',
'stockCode', json_build_object(
               'stockCode', '01',
               'name', 'KUNDENFAHRZEUG - CUSTOMER VEHICLE',
               'displayName', '01 (KUNDENFAHRZEUG - CUSTOMER VEHICLE)'
             ),
'indicationOfDeliveryDate', '{}'::json,
'registrationCertControl', json_build_object(
                             'code', '02',
                             'name', 'Versand an ABH und sonstige Empfänger',
                             'displayName', '02 (Versand an ABH und sonstige Empfänger)'
                           ),
'registrationCertRecipient', 'AHK500'
)
FROM order_management.brand b
WHERE b.name = 'Knaus';


INSERT INTO order_management.brand_additional_order_info (created_by, created_date,
	last_modified_by, last_modified_date, brand_id, order_transmission)
SELECT 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, b.id,
json_build_object(
'automatedTransmission', false,
'companyName', 'BwFuhrparkService GmbH',
'isPortfolioModelName', false,
'poBox', '',
'street', 'Maarstrasse 63',
'postCode', '53842',
'city', 'Troisdorf-Spich',
'country', json_build_object(
                        'code', 'D',
                        'name', 'DEUTSCHLAND',
                        'displayName', 'D (DEUTSCHLAND)'
                      ),
'bbUse', '{}'::json,
'quantityDiscountNumber', '78B10700',
'stockCode', '{}'::json,
'indicationOfDeliveryDate', json_build_object(
                                                          'code', '4',
                                                          'name', 'LIEFERTERMIN WIRD MIT 2 MONATEN ANGEGEBEN',
                                                          'displayName', '4 (LIEFERTERMIN WIRD MIT 2 MONATEN ANGEGEBEN)'
                                                        ),
'registrationCertControl', json_build_object(
                             'code', '02',
                             'name', 'Versand an ABH und sonstige Empfänger',
                             'displayName', '02 (Versand an ABH und sonstige Empfänger)'
                           ),
'registrationCertRecipient', 'KBBMI1'
)
FROM order_management.brand b
WHERE b.name = 'BWFPS';


INSERT INTO order_management.brand_additional_order_info (created_by, created_date,
	last_modified_by, last_modified_date, brand_id, order_transmission)
SELECT 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, b.id,
json_build_object(
'automatedTransmission', false,
'companyName', 'Sixt GmbH & Co.',
'isPortfolioModelName', false,
'poBox', '',
'street', 'Zugspitzstr. 1',
'postCode', '82049',
'city', 'Pullach',
'country', json_build_object(
                        'code', 'D',
                        'name', 'DEUTSCHLAND',
                        'displayName', 'D (DEUTSCHLAND)'
                      ),
'bbUse', '{}'::json,
'quantityDiscountNumber', '',
'stockCode', '{}'::json,
'indicationOfDeliveryDate', '{}'::json,
'registrationCertControl', '{}'::json,
'registrationCertRecipient', ''
)
FROM order_management.brand b
WHERE b.name = 'Sixt';