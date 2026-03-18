INSERT INTO order_management.brand (id, active, customer_number, name, nst_prefix, organization_code, prebooking,
                                    target_market, created_by,
                                    created_date, last_modified_by, last_modified_date,
                                    afab_area_code, legal_name, order_lead_time)
VALUES (1, true, '1', 'Knaus', 'K', '12345', true, 'de_RM', 'SYSTEM', current_timestamp, 'SYSTEM',
        current_timestamp, 293, 'Knaus GmbH', 42);

INSERT INTO order_management.model (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                    baumuster, customer_model_name, nst, nst_de, sales_reference_name, brand_id)
VALUES (1, 'anonymousUser', '2023-06-26 13:02:52.431745', 'SYSTEM', '2023-06-26 13:02:52.431745', true, 91013313,
        '317 CDI Sprinter LHD', 'K01', '004', 'Sprinter 315', 1);
INSERT INTO order_management.model (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                    baumuster, customer_model_name, nst, nst_de, sales_reference_name, brand_id)
VALUES (2, 'anonymousUser', '2023-06-26 13:02:52.452176', 'SYSTEM', '2023-06-26 13:02:52.452176', true, 91013313,
        '317 CDI Sprinter LHD', 'K02', '007', 'Sprinter 317', 1);
INSERT INTO order_management.model (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                    baumuster, customer_model_name, nst, nst_de, sales_reference_name, brand_id)
VALUES (3, 'anonymousUser', '2023-06-26 13:02:52.462623', 'SYSTEM', '2023-06-26 13:02:52.462623', true, 91013323,
        '315 CDI Sprinter RHD', 'K03', '004', 'Sprinter 315"', 1);
INSERT INTO order_management.model (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                    baumuster, customer_model_name, nst, nst_de, sales_reference_name, brand_id)
VALUES (4, 'anonymousUser', '2023-06-26 13:02:52.474602', 'SYSTEM', '2023-06-26 13:02:52.474602', true, 91013323,
        '317 CDI Sprinter RHD', 'K04', '007', 'Sprinter 317', 1);
INSERT INTO order_management.model (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                    baumuster, customer_model_name, nst, nst_de, sales_reference_name, brand_id)
VALUES (5, 'anonymousUser', '2023-06-26 13:02:52.491536', 'SYSTEM', '2023-06-26 13:02:52.491536', true, 91014313,
        '415 CDI Sprinter LHD', 'K05', '004', 'Sprinter 415', 1);
INSERT INTO order_management.model (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                    baumuster, customer_model_name, nst, nst_de, sales_reference_name, brand_id)
VALUES (6, 'anonymousUser', '2023-06-26 13:02:52.504156', 'SYSTEM', '2023-06-26 13:02:52.504156', true, 91014313,
        '417 CDI Sprinter LHD', 'K06', '007', 'Sprinter 417', 1);
INSERT INTO order_management.model (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                    baumuster, customer_model_name, nst, nst_de, sales_reference_name, brand_id)
VALUES (7, 'anonymousUser', '2023-06-26 13:02:52.515715', 'SYSTEM', '2023-06-26 13:02:52.515715', true, 91014323,
        '415 CDI Sprinter RHD', 'K07', '004', 'Sprinter 415', 1);

INSERT INTO order_management.model (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                    baumuster, customer_model_name, nst, nst_de, sales_reference_name, brand_id)
VALUES (8, 'anonymousUser', '2023-06-26 13:02:52.515715', 'SYSTEM', '2023-06-26 13:02:52.515715', true, 91014323,
        '417 CDI Sprinter RHD', 'K08', '004', 'Sprinter 417', 1);

INSERT INTO order_management.configuration (created_by, created_date, last_modified_by, last_modified_date, active,
                                            base_price, option_list, vehicle_model_name, model_id)
VALUES ('SYSTEM', current_timestamp, 'SYSTEM', current_timestamp, true, 39260, '[
  {
    "id": "D-EUR2",
    "componentSortId": 0,
    "codeType": "D",
    "legacyCodeType": "D",
    "code": "EUR2",
    "name": "EUR Duplikatscode 2",
    "componentType": "SPECIAL_EQUIPMENT",
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": false,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": false
  },
  {
    "id": "0-IC9",
    "componentSortId": 1,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "IC9",
    "name": "Triebkopf",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": false
  },
  {
    "id": "0-A50",
    "componentSortId": 5,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "A50",
    "name": "Vorderachse mit erhГ¶hter Traglast",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 1.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 396.27,
      "netPrice": 333.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-B01",
    "componentSortId": 6,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "B01",
    "name": "FahrzeugausfГјhrung fГјr Hochlast",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-B25",
    "componentSortId": 7,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "B25",
    "name": "Feststellbremse elektrisch",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 408.17,
      "netPrice": 343.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-BA3",
    "componentSortId": 8,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "BA3",
    "name": "Aktiver Brems-Assistent",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-RD9",
    "componentSortId": 9,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "RD9",
    "name": "Bereifung ohne Vorgabe Fabrikat",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-RC3",
    "componentSortId": 10,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "RC3",
    "name": "Ganzjahresreifen Camper CP",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-RG8",
    "componentSortId": 11,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "RG8",
    "name": "Bereifung 225/75 R16 C",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 35.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-RM0",
    "componentSortId": 12,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "RM0",
    "name": "Ganzjahresreifen",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-Z3S",
    "componentSortId": 13,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "Z3S",
    "name": "Anpassung Sonderumfang Reifen",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": -35.7,
      "netPrice": -30.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-XL8",
    "componentSortId": 14,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XL8",
    "name": "Gewichtsvariante 3.880 kg",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": -348.67,
      "netPrice": -293.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-E3S",
    "componentSortId": 15,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E3S",
    "name": "VorrГјstung Sitzbelegungserkennung Fahrersitz",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 89.25,
      "netPrice": 75.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-Z4W",
    "componentSortId": 16,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "Z4W",
    "name": "Fertigung Ludwigsfelde",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-Z52",
    "componentSortId": 17,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "Z52",
    "name": "ECE-AusfГјhrung",
    "componentType": "SPECIAL_EQUIPMENT",
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-XU1",
    "componentSortId": 18,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XU1",
    "name": "Schilder / Druckschriften deutsch",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-X88",
    "componentSortId": 19,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "X88",
    "name": "Pflicht Aufbau mit VertrГ¤glichkeitsbestГ¤tigung",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-XC1",
    "componentSortId": 20,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XC1",
    "name": "COC-Papiere, unvollstГ¤ndig",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-XQ1",
    "componentSortId": 21,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XQ1",
    "name": "VIN codierte Fahrzeugdaten mit PrГјfziffer",
    "componentType": "SPECIAL_EQUIPMENT",
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-XV1",
    "componentSortId": 22,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XV1",
    "name": "Bezugsmasse mindestens 2381 kg notwendig",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-XW3",
    "componentSortId": 23,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XW3",
    "name": "Wegfall Zulassungsbescheinigung, Teil II",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-Z2N",
    "componentSortId": 24,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "Z2N",
    "name": "Zulassung N2",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-ZQ0",
    "componentSortId": 25,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "ZQ0",
    "name": "Steuerung Zulassungsdok. bei Eingabe Deltagewicht",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-IC1",
    "componentSortId": 29,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "IC1",
    "name": "Baureihe C907 / C910 Sprinter",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": false
  },
  {
    "id": "0-WQ2",
    "componentSortId": 36,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "WQ2",
    "name": "Steuercode Vertrieb",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": false,
    "selected": false,
    "fixed": false,
    "hidden": true,
    "pseudoCode": false,
    "rebatable": false
  },
  {
    "id": "0-XW9",
    "componentSortId": 37,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XW9",
    "name": "Steuercode Umstellung WLTP",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-XY3",
    "componentSortId": 38,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XY3",
    "name": "Modelljahr 3",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-XZ0",
    "componentSortId": 39,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XZ0",
    "name": "Modellgeneration 0",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-I35",
    "componentSortId": 26,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "I35",
    "name": "Leermasse nach EG-N1 Fzg ( 0-2075 )",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": false,
    "selected": false,
    "fixed": false,
    "hidden": true,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-I36",
    "componentSortId": 27,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "I36",
    "name": "Leermasse nach EG-N1 Fzg ( 2076-2355 )",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": false,
    "selected": false,
    "fixed": false,
    "hidden": true,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-I37",
    "componentSortId": 28,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "I37",
    "name": "Leermasse nach EG-N1 Fzg ( 2356- )",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": false,
    "selected": false,
    "fixed": false,
    "hidden": true,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-E4A",
    "componentSortId": 41,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E4A",
    "name": "Antennenschnittstelle f. Radio, Navi u. Mobilfunk",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 60.69,
      "netPrice": 51.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-E7A",
    "componentSortId": 42,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E7A",
    "name": "VorrГјstung digitales Radio (DAB)",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 435.54,
      "netPrice": 366.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-EP7",
    "componentSortId": 43,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "EP7",
    "name": "VorrГјstung Elektrik fГјr Hecklautsprecher",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 101.15,
      "netPrice": 85.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-ER0",
    "componentSortId": 44,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "ER0",
    "name": "RadiovorrГјstung",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 1.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-ED4",
    "componentSortId": 45,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "ED4",
    "name": "Vliesbatterie 12 V 92 Ah",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 26.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-ES0",
    "componentSortId": 46,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "ES0",
    "name": "Starthilfe - Kontakt",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-M46",
    "componentSortId": 47,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "M46",
    "name": "Generator 14 V / 220 A",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 1.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 236.81,
      "netPrice": 199.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-E1R",
    "componentSortId": 48,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E1R",
    "name": "Hauptsicherungen zusГ¤tzlich, Reisemobil",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 69.02,
      "netPrice": 58.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-E1U",
    "componentSortId": 49,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E1U",
    "name": "USB-Steckdose 5 V",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 39.27,
      "netPrice": 33.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-E3D",
    "componentSortId": 50,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E3D",
    "name": "VorrГјstung DSP Box",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 101.15,
      "netPrice": 85.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-E5M",
    "componentSortId": 51,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E5M",
    "name": "Erweiterung PSM Standardkontakt",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 89.25,
      "netPrice": 75.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-ED5",
    "componentSortId": 52,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "ED5",
    "name": "Parametrierbares Sondermodul",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 1.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 558.11,
      "netPrice": 469.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-J1D",
    "componentSortId": 53,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "J1D",
    "name": "VorrГјstung Gurtwarneinrichtung fГјr Fahrersitz",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 89.25,
      "netPrice": 75.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-J1E",
    "componentSortId": 54,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "J1E",
    "name": "VorrГјstung Gurtwarneinrichtung fГјr Beifahrersitz",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-J92",
    "componentSortId": 55,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "J92",
    "name": "Wegfall Tachograf",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-J10",
    "componentSortId": 56,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "J10",
    "name": "Tachometer km/h",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-C6L",
    "componentSortId": 57,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "C6L",
    "name": "Multifunktionslenkrad",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-CL1",
    "componentSortId": 58,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "CL1",
    "name": "Lenkrad in Neigung und HГ¶he verstellbar",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 2.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 172.55,
      "netPrice": 145.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-J65",
    "componentSortId": 59,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "J65",
    "name": "Aussentemperaturanzeige",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-JA8",
    "componentSortId": 60,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "JA8",
    "name": "Seitenwind-Assistent",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-JH3",
    "componentSortId": 61,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "JH3",
    "name": "Kommunikationsmodul (LTE) fГјr digitale Dienste",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-JW5",
    "componentSortId": 62,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "JW5",
    "name": "Spurhalte-Assistent",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-LA2",
    "componentSortId": 63,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "LA2",
    "name": "Fahrlichtassistent",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-M94",
    "componentSortId": 64,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "M94",
    "name": "Fahrzeug ohne Geschwindigkeits-Begrenzung EG",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-E07",
    "componentSortId": 65,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E07",
    "name": "Berganfahrhilfe",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 135.66,
      "netPrice": 114.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-MS1",
    "componentSortId": 66,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "MS1",
    "name": "TEMPOMAT",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 408.17,
      "netPrice": 343.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-S90",
    "componentSortId": 67,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "S90",
    "name": "Wegfall Fahrersitz",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": -171.36,
      "netPrice": -144.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-S91",
    "componentSortId": 68,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "S91",
    "name": "Wegfall Beifahrersitz",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": -152.32,
      "netPrice": -128.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-SA5",
    "componentSortId": 69,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "SA5",
    "name": "Airbag Fahrer",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 1.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-SA6",
    "componentSortId": 70,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "SA6",
    "name": "Airbag Beifahrer",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 3.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 624.75,
      "netPrice": 525.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-FG8",
    "componentSortId": 71,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "FG8",
    "name": "Cupholder vorn",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 47.6,
      "netPrice": 40.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-FJ1",
    "componentSortId": 72,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "FJ1",
    "name": "Klappdeckel fГјr Ablagefach",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 1.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 140.42,
      "netPrice": 118.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-Y10",
    "componentSortId": 73,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "Y10",
    "name": "Verbandstasche",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-Y44",
    "componentSortId": 74,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "Y44",
    "name": "Warndreieck",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 1.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-HH2",
    "componentSortId": 75,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "HH2",
    "name": "Warmluft-Zusatzheizung elektrisch",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 1.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-HH9",
    "componentSortId": 76,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "HH9",
    "name": "halbautomatisch geregelt Klimaanlage TEMPMATIC",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 17.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 2566.83,
      "netPrice": 2157.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-H1I",
    "componentSortId": 77,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "H1I",
    "name": "WeitwurfdГјsen in I-Tafel",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-MU3",
    "componentSortId": 78,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "MU3",
    "name": "OM 654 DE 20 LA 110 kW (150 PS) 3800/min",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 225.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-MR0",
    "componentSortId": 80,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "MR0",
    "name": "Abgasstufe E (fГјr schwere Nutzfahrzeuge)",
    "componentType": "SPECIAL_EQUIPMENT",
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-XM1",
    "componentSortId": 81,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XM1",
    "name": "GerГ¤uschmaГџnahmen",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 5.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-MJ8",
    "componentSortId": 82,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "MJ8",
    "name": "ECO Start-Stopp-Funktion",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 2.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-GE9",
    "componentSortId": 83,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "GE9",
    "name": "6-Gang-Schaltgetriebe",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 65.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-K12",
    "componentSortId": 84,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "K12",
    "name": "Haupttank 65 Liter",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 61.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-P08",
    "componentSortId": 85,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "P08",
    "name": "Abdeckung zur ГњberfГјhrung",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 282.03,
      "netPrice": 237.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": false
  },
  {
    "id": "0-F68",
    "componentSortId": 86,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "F68",
    "name": "AuГџenspiegel heizbar und elektrisch verstellbar",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 380.8,
      "netPrice": 320.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-FS1",
    "componentSortId": 87,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "FS1",
    "name": "Spiegelhalter, verlГ¤ngert",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 2.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 67.83,
      "netPrice": 57.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-E57",
    "componentSortId": 88,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E57",
    "name": "Elektrik fГјr AnhГ¤ngersteckdose",
    "componentType": "SPECIAL_EQUIPMENT",
    "priceInformation": {
      "price": 171.36,
      "netPrice": 144.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-QB1",
    "componentSortId": 89,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "QB1",
    "name": "Fahrzeug- VorrГјstung fГјr AH-Last bis 2000 kg",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-L94",
    "componentSortId": 90,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "L94",
    "name": "Wegfall Parklicht",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-L91",
    "componentSortId": 91,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "L91",
    "name": "VorrГјstung LED Heckleuchten",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": -3.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 72.59,
      "netPrice": 61.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-JW2",
    "componentSortId": 92,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "JW2",
    "name": "Deaktivierung Lampenausfallkontrolle",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 53.55,
      "netPrice": 45.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-LE1",
    "componentSortId": 93,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "LE1",
    "name": "Adaptives Bremslicht",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-LV6",
    "componentSortId": 94,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "LV6",
    "name": "VorrГјstung elektr. Umfang fГјr 3. Bremsleuchte",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 33.32,
      "netPrice": 28.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-F28",
    "componentSortId": 95,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "F28",
    "name": "Podest mit TГјren",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": -9.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": -152.32,
      "netPrice": -128.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-EA5",
    "componentSortId": 96,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "EA5",
    "name": "VorrГјstung Zentralverrieglung fГјr AufbautГјren",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 58.31,
      "netPrice": 49.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-FW1",
    "componentSortId": 97,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "FW1",
    "name": "Wegfall FahrerhausrГјckwand",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": -34.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-H21",
    "componentSortId": 98,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "H21",
    "name": "WГ¤rmed. Glas mit Bandfilter an der Frontscheibe",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-CM2",
    "componentSortId": 99,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "CM2",
    "name": "StoГџfГ¤nger und Anbauteile in Wagenfarbe lackiert",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 772.31,
      "netPrice": 649.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-CN2",
    "componentSortId": 100,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "CN2",
    "name": "KГјhlergrillrahmen in Wagenfarbe",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-EW6",
    "componentSortId": 101,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "EW6",
    "name": "VorrГјstung Remote Services Plus\r",
    "componentType": "SPECIAL_EQUIPMENT",
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-EY5",
    "componentSortId": 102,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "EY5",
    "name": "Mercedes-Benz Notrufsystem",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-EY6",
    "componentSortId": 103,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "EY6",
    "name": "Pannenmanagement",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "0-RS3",
    "componentSortId": 104,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "RS3",
    "name": "StahlrГ¤der 6,5 J x 16",
    "componentType": "WHEELS",
    "weight": {
      "amount": 23.0,
      "unit": "kg"
    },
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  },
  {
    "id": "2-9197",
    "componentSortId": 105,
    "codeType": "2",
    "legacyCodeType": null,
    "code": "9197",
    "name": "obsidianschwarz metallic",
    "componentType": "PAINTS",
    "priceInformation": {
      "price": 1616.02,
      "netPrice": 1358.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true
  }
]', '9100-XZ0', 5);

INSERT INTO order_management.configuration (created_by, created_date, last_modified_by, last_modified_date, active,
                                            base_price, product_structure, option_list, vehicle_model_name, model_id)
VALUES ('SYSTEM', current_timestamp, 'SYSTEM', current_timestamp, true, 42650, 'VS30', '[
  {
    "id": "D-EUR5",
    "componentSortId": 0,
    "codeType": "D",
    "legacyCodeType": "D",
    "code": "EUR5",
    "name": "EUR Duplikatscode 5",
    "componentType": "SPECIAL_EQUIPMENT",
    "secondLevelCategoryName": "Duplikatscodegruppe Level 1",
    "secondLevelCategorySortId": 2,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": false,
    "healing": false
  },
  {
    "id": "0-IC9",
    "componentSortId": 1,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "IC9",
    "name": "Triebkopf",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Lines, Pakete und Varianten",
    "secondLevelCategorySortId": 5,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": false,
    "healing": true
  },
  {
    "id": "0-IG4",
    "componentSortId": 2,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "IG4",
    "name": "Standard",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Lines, Pakete und Varianten",
    "secondLevelCategorySortId": 5,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-IG5",
    "componentSortId": 3,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "IG5",
    "name": "Basic",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Lines, Pakete und Varianten",
    "secondLevelCategorySortId": 5,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-X2R",
    "componentSortId": 4,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "X2R",
    "name": "Pflicht zum Reisemobilumbau durch Aufbauhersteller",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Lines, Pakete und Varianten",
    "secondLevelCategorySortId": 5,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-A50",
    "componentSortId": 5,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "A50",
    "name": "Vorderachse mit erhöhter Traglast",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 1.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Fahrwerk",
    "secondLevelCategorySortId": 17,
    "priceInformation": {
      "price": 396.27,
      "netPrice": 333.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-B01",
    "componentSortId": 6,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "B01",
    "name": "Fahrzeugausführung für Hochlast",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Fahrwerk",
    "secondLevelCategorySortId": 17,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-B25",
    "componentSortId": 7,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "B25",
    "name": "Feststellbremse elektrisch",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Fahrwerk",
    "secondLevelCategorySortId": 17,
    "priceInformation": {
      "price": 408.17,
      "netPrice": 343.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-BA3",
    "componentSortId": 8,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "BA3",
    "name": "Aktiver Brems-Assistent",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Fahrwerk",
    "secondLevelCategorySortId": 17,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-RD9",
    "componentSortId": 9,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "RD9",
    "name": "Bereifung ohne Vorgabe Fabrikat",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Fahrwerk",
    "secondLevelCategorySortId": 17,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-RH3",
    "componentSortId": 10,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "RH3",
    "name": "Bereifung 235/60 R17 C",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 30.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Fahrwerk",
    "secondLevelCategorySortId": 17,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-RM7",
    "componentSortId": 11,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "RM7",
    "name": "Sommerreifen",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Fahrwerk",
    "secondLevelCategorySortId": 17,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-RR0",
    "componentSortId": 12,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "RR0",
    "name": "Reifen, rollwiderstandsoptimiert",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Fahrwerk",
    "secondLevelCategorySortId": 17,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-RY2",
    "componentSortId": 13,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "RY2",
    "name": "Reifendrucküberwachung an VA u. HA, drahtlos",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Fahrwerk",
    "secondLevelCategorySortId": 17,
    "priceInformation": {
      "price": 481.95,
      "netPrice": 405.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-Z3S",
    "componentSortId": 14,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "Z3S",
    "name": "Anpassung Sonderumfang Reifen",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Fahrwerk",
    "secondLevelCategorySortId": 17,
    "priceInformation": {
      "price": -35.7,
      "netPrice": -30.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-XL8",
    "componentSortId": 15,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XL8",
    "name": "Gewichtsvariante 3.880 kg",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Fahrwerk",
    "secondLevelCategorySortId": 17,
    "priceInformation": {
      "price": -348.67,
      "netPrice": -293.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-BH1",
    "componentSortId": 16,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "BH1",
    "name": "HOLD-Funktion",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Sachverhalte",
    "secondLevelCategorySortId": 21,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-E3S",
    "componentSortId": 17,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E3S",
    "name": "Vorrüstung Sitzbelegungserkennung Fahrersitz",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Sachverhalte",
    "secondLevelCategorySortId": 21,
    "priceInformation": {
      "price": 89.25,
      "netPrice": 75.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-FM3",
    "componentSortId": 18,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "FM3",
    "name": "WET WIPER SYSTEM",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Sachverhalte",
    "secondLevelCategorySortId": 21,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-Z4W",
    "componentSortId": 19,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "Z4W",
    "name": "Fertigung Ludwigsfelde",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-Z52",
    "componentSortId": 20,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "Z52",
    "name": "ECE-Ausführung",
    "componentType": "SPECIAL_EQUIPMENT",
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-XU1",
    "componentSortId": 21,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XU1",
    "name": "Schilder / Druckschriften deutsch",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-X88",
    "componentSortId": 22,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "X88",
    "name": "Pflicht Aufbau mit Verträglichkeitsbestätigung",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-XC1",
    "componentSortId": 23,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XC1",
    "name": "COC-Papiere, unvollständig",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-XQ1",
    "componentSortId": 24,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XQ1",
    "name": "VIN codierte Fahrzeugdaten mit Prüfziffer",
    "componentType": "SPECIAL_EQUIPMENT",
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-XV1",
    "componentSortId": 25,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XV1",
    "name": "Bezugsmasse mindestens 2381 kg notwendig",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-XW3",
    "componentSortId": 26,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XW3",
    "name": "Wegfall Zulassungsbescheinigung, Teil II",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-Z2N",
    "componentSortId": 27,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "Z2N",
    "name": "Zulassung N2",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-ZQ0",
    "componentSortId": 28,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "ZQ0",
    "name": "Steuerung Zulassungsdok. bei Eingabe Deltagewicht",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-804",
    "componentSortId": 32,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "804",
    "name": "AEJ X3/1",
    "componentType": "SPECIAL_EQUIPMENT",
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-IC1",
    "componentSortId": 33,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "IC1",
    "name": "Baureihe C907 / C910 Sprinter",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": false,
    "healing": true
  },
  {
    "id": "0-IF0",
    "componentSortId": 34,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "IF0",
    "name": "Baureihe C910 VS30 FWD",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": false,
    "healing": true
  },
  {
    "id": "0-IK0",
    "componentSortId": 35,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "IK0",
    "name": "Komplettfahrzeug",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": false,
    "healing": true
  },
  {
    "id": "0-IL5",
    "componentSortId": 36,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "IL5",
    "name": "Linkslenker",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": false,
    "healing": true
  },
  {
    "id": "0-IS0",
    "componentSortId": 37,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "IS0",
    "name": "Radstand 0 mm",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": false,
    "healing": true
  },
  {
    "id": "0-IT9",
    "componentSortId": 38,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "IT9",
    "name": "4,0 Tonner",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": false,
    "healing": true
  },
  {
    "id": "0-KP7",
    "componentSortId": 39,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "KP7",
    "name": "Abgasreinigung SCR Generation 4",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 28.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-WQ2",
    "componentSortId": 40,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "WQ2",
    "name": "Steuercode Vertrieb",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": false,
    "selected": false,
    "fixed": false,
    "hidden": true,
    "pseudoCode": false,
    "rebatable": false,
    "healing": false
  },
  {
    "id": "0-XW9",
    "componentSortId": 41,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XW9",
    "name": "Steuercode Umstellung WLTP",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-XY4",
    "componentSortId": 42,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XY4",
    "name": "Modelljahr 4",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-XZ0",
    "componentSortId": 43,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XZ0",
    "name": "Modellgeneration 0",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-Z2E",
    "componentSortId": 44,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "Z2E",
    "name": "Länderausführung EU - EFTA - UK",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": false,
    "healing": true
  },
  {
    "id": "0-I35",
    "componentSortId": 29,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "I35",
    "name": "Leermasse nach EG-N1 Fzg ( 0-2075 )",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": false,
    "selected": false,
    "fixed": false,
    "hidden": true,
    "pseudoCode": false,
    "rebatable": true,
    "healing": false
  },
  {
    "id": "0-I36",
    "componentSortId": 30,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "I36",
    "name": "Leermasse nach EG-N1 Fzg ( 2076-2355 )",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": false,
    "selected": false,
    "fixed": false,
    "hidden": true,
    "pseudoCode": false,
    "rebatable": true,
    "healing": false
  },
  {
    "id": "0-I37",
    "componentSortId": 31,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "I37",
    "name": "Leermasse nach EG-N1 Fzg ( 2356- )",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Weitere Ausstattungen",
    "secondLevelCategorySortId": 29,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": false,
    "selected": false,
    "fixed": false,
    "hidden": true,
    "pseudoCode": false,
    "rebatable": true,
    "healing": false
  },
  {
    "id": "0-E1B",
    "componentSortId": 45,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E1B",
    "name": "Ablage für Smartphones incl. Wireless Charging",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 2.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 224.91,
      "netPrice": 189.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-E1D",
    "componentSortId": 46,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E1D",
    "name": "digitales Radio (DAB)",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-E1X",
    "componentSortId": 47,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E1X",
    "name": "MBUX Multimediasystem Zeitabschaltung verlängert",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-E4A",
    "componentSortId": 48,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E4A",
    "name": "Antennenschnittstelle f. Radio, Navi u. Mobilfunk",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 60.69,
      "netPrice": 51.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-E4M",
    "componentSortId": 49,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E4M",
    "name": "MBUX Multimediasystem mit 10,25 Zoll Touchscreen",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 5.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 3004.75,
      "netPrice": 2525.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-EP7",
    "componentSortId": 50,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "EP7",
    "name": "Vorrüstung Elektrik für Hecklautsprecher",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 101.15,
      "netPrice": 85.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-EX9",
    "componentSortId": 51,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "EX9",
    "name": "3 Jahre kostenfreie Kartendaten-Updates",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-XO5",
    "componentSortId": 52,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XO5",
    "name": "Digitale Betriebsanleitung",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-ED4",
    "componentSortId": 53,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "ED4",
    "name": "Vliesbatterie 12 V 92 Ah",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 26.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-ES0",
    "componentSortId": 54,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "ES0",
    "name": "Starthilfe - Kontakt",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-M46",
    "componentSortId": 55,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "M46",
    "name": "Generator 14 V / 220 A",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 1.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 236.81,
      "netPrice": 199.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-E1R",
    "componentSortId": 56,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E1R",
    "name": "Hauptsicherungen zusätzlich, Reisemobil",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 69.02,
      "netPrice": 58.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-E1U",
    "componentSortId": 57,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E1U",
    "name": "USB-Steckdose 5 V",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-E3D",
    "componentSortId": 58,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E3D",
    "name": "Vorrüstung DSP Box",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 101.15,
      "netPrice": 85.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-E5M",
    "componentSortId": 59,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E5M",
    "name": "Erweiterung PSM Standardkontakt",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 89.25,
      "netPrice": 75.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-ED5",
    "componentSortId": 60,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "ED5",
    "name": "Parametrierbares Sondermodul",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 1.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 558.11,
      "netPrice": 469.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-ES5",
    "componentSortId": 61,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "ES5",
    "name": "Ladepaket Instrumententafel",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 101.15,
      "netPrice": 85.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-FR7",
    "componentSortId": 62,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "FR7",
    "name": "Vorrüstung Elektrik Rückfahrhilfe",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 1.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 98.77,
      "netPrice": 83.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-J1D",
    "componentSortId": 63,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "J1D",
    "name": "Vorrüstung Gurtwarneinrichtung für Fahrersitz",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 89.25,
      "netPrice": 75.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-J1E",
    "componentSortId": 64,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "J1E",
    "name": "Vorrüstung Gurtwarneinrichtung für Beifahrersitz",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-J92",
    "componentSortId": 65,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "J92",
    "name": "Wegfall Tachograf",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-J10",
    "componentSortId": 66,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "J10",
    "name": "Tachometer km/h",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-C6L",
    "componentSortId": 67,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "C6L",
    "name": "Multifunktionslenkrad",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-CL1",
    "componentSortId": 68,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "CL1",
    "name": "Lenkrad in Neigung und Höhe verstellbar",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 2.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 172.55,
      "netPrice": 145.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-J65",
    "componentSortId": 69,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "J65",
    "name": "Aussentemperaturanzeige",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-JA8",
    "componentSortId": 70,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "JA8",
    "name": "Seitenwind-Assistent",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-JA9",
    "componentSortId": 71,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "JA9",
    "name": "Verkehrszeichen-Assistent",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 417.69,
      "netPrice": 351.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-JB4",
    "componentSortId": 72,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "JB4",
    "name": "Aktiver Spurhalte-Assistent",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 630.7,
      "netPrice": 530.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-JF1",
    "componentSortId": 73,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "JF1",
    "name": "Regensensor",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-JH3",
    "componentSortId": 74,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "JH3",
    "name": "Kommunikationsmodul (LTE) für digitale Dienste",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-JK5",
    "componentSortId": 75,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "JK5",
    "name": "Kombiinstrument mit Farbdisplay",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-LA2",
    "componentSortId": 76,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "LA2",
    "name": "Fahrlichtassistent",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-M94",
    "componentSortId": 77,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "M94",
    "name": "Fahrzeug ohne Geschwindigkeits-Begrenzung EG",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-E07",
    "componentSortId": 78,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E07",
    "name": "Berganfahrhilfe",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-ET4",
    "componentSortId": 79,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "ET4",
    "name": "Aktiver Abstands-Assistent DISTRONIC",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Radio, Instrumente und Elektrik",
    "secondLevelCategorySortId": 43,
    "priceInformation": {
      "price": 1213.8,
      "netPrice": 1020.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-S90",
    "componentSortId": 80,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "S90",
    "name": "Wegfall Fahrersitz",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Innenausstattung, Heizung und Klima",
    "secondLevelCategorySortId": 56,
    "priceInformation": {
      "price": -171.36,
      "netPrice": -144.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-S91",
    "componentSortId": 81,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "S91",
    "name": "Wegfall Beifahrersitz",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Innenausstattung, Heizung und Klima",
    "secondLevelCategorySortId": 56,
    "priceInformation": {
      "price": -152.32,
      "netPrice": -128.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-SA5",
    "componentSortId": 82,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "SA5",
    "name": "Airbag Fahrer",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 1.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Innenausstattung, Heizung und Klima",
    "secondLevelCategorySortId": 56,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-SA6",
    "componentSortId": 83,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "SA6",
    "name": "Airbag Beifahrer",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 3.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Innenausstattung, Heizung und Klima",
    "secondLevelCategorySortId": 56,
    "priceInformation": {
      "price": 624.75,
      "netPrice": 525.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-FG8",
    "componentSortId": 84,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "FG8",
    "name": "Cupholder vorn",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Innenausstattung, Heizung und Klima",
    "secondLevelCategorySortId": 56,
    "priceInformation": {
      "price": 74.97,
      "netPrice": 63.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-FJ1",
    "componentSortId": 85,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "FJ1",
    "name": "Klappdeckel für Ablagefach",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 1.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Innenausstattung, Heizung und Klima",
    "secondLevelCategorySortId": 56,
    "priceInformation": {
      "price": 140.42,
      "netPrice": 118.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-FJ4",
    "componentSortId": 86,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "FJ4",
    "name": "Ablagefach unter Cockpit",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Innenausstattung, Heizung und Klima",
    "secondLevelCategorySortId": 56,
    "priceInformation": {
      "price": 60.69,
      "netPrice": 51.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-CL3",
    "componentSortId": 87,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "CL3",
    "name": "Lederlenkrad",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Innenausstattung, Heizung und Klima",
    "secondLevelCategorySortId": 56,
    "priceInformation": {
      "price": 255.85,
      "netPrice": 215.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-XM4",
    "componentSortId": 88,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XM4",
    "name": "Akustikpaket",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 1.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Innenausstattung, Heizung und Klima",
    "secondLevelCategorySortId": 56,
    "priceInformation": {
      "price": 74.97,
      "netPrice": 63.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-Y10",
    "componentSortId": 89,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "Y10",
    "name": "Verbandstasche",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Innenausstattung, Heizung und Klima",
    "secondLevelCategorySortId": 56,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-Y44",
    "componentSortId": 90,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "Y44",
    "name": "Warndreieck",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 1.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Innenausstattung, Heizung und Klima",
    "secondLevelCategorySortId": 56,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-HH2",
    "componentSortId": 91,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "HH2",
    "name": "Warmluft-Zusatzheizung elektrisch",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 1.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Innenausstattung, Heizung und Klima",
    "secondLevelCategorySortId": 56,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-H1I",
    "componentSortId": 92,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "H1I",
    "name": "Weitwurfdüsen in I-Tafel",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Innenausstattung, Heizung und Klima",
    "secondLevelCategorySortId": 56,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-HH4",
    "componentSortId": 93,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "HH4",
    "name": "Klimatisierungsautomatik THERMOTRONIC",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 18.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Innenausstattung, Heizung und Klima",
    "secondLevelCategorySortId": 56,
    "priceInformation": {
      "price": 3215.38,
      "netPrice": 2702.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-MU5",
    "componentSortId": 94,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "MU5",
    "name": "OM 654 DE 20 LA 125 kW (170 PS) 3800/min",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 205.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Motoren und Getriebe",
    "secondLevelCategorySortId": 66,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-MP6",
    "componentSortId": 95,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "MP6",
    "name": "Motorausführung Euro VI",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Motoren und Getriebe",
    "secondLevelCategorySortId": 66,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-MR0",
    "componentSortId": 96,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "MR0",
    "name": "Abgasstufe E (für schwere Nutzfahrzeuge)",
    "componentType": "SPECIAL_EQUIPMENT",
    "secondLevelCategoryName": "Motoren und Getriebe",
    "secondLevelCategorySortId": 66,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-XM1",
    "componentSortId": 97,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "XM1",
    "name": "Geräuschmaßnahmen",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 5.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Motoren und Getriebe",
    "secondLevelCategorySortId": 66,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-MJ8",
    "componentSortId": 98,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "MJ8",
    "name": "ECO Start-Stopp-Funktion",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 2.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Motoren und Getriebe",
    "secondLevelCategorySortId": 66,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-GK8",
    "componentSortId": 99,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "GK8",
    "name": "9G-TRONIC",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 95.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Motoren und Getriebe",
    "secondLevelCategorySortId": 66,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-KB8",
    "componentSortId": 100,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "KB8",
    "name": "Haupttank 92 Liter",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 85.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Motoren und Getriebe",
    "secondLevelCategorySortId": 66,
    "priceInformation": {
      "price": 405.79,
      "netPrice": 341.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-P08",
    "componentSortId": 101,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "P08",
    "name": "Abdeckung zur Überführung",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 282.03,
      "netPrice": 237.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": false,
    "healing": true
  },
  {
    "id": "0-F68",
    "componentSortId": 102,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "F68",
    "name": "Außenspiegel heizbar und elektrisch verstellbar",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 380.8,
      "netPrice": 320.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-FS1",
    "componentSortId": 103,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "FS1",
    "name": "Spiegelhalter, verlängert",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 2.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 67.83,
      "netPrice": 57.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-F61",
    "componentSortId": 104,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "F61",
    "name": "Innenspiegel",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 80.92,
      "netPrice": 68.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-E57",
    "componentSortId": 105,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "E57",
    "name": "Elektrik für Anhängersteckdose",
    "componentType": "SPECIAL_EQUIPMENT",
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 171.36,
      "netPrice": 144.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-QB1",
    "componentSortId": 106,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "QB1",
    "name": "Fahrzeug- Vorrüstung für AH-Last bis 2000 kg",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-L13",
    "componentSortId": 107,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "L13",
    "name": "Nebelscheinwerfer mit Abbiegelicht",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 292.74,
      "netPrice": 246.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-LG7",
    "componentSortId": 108,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "LG7",
    "name": "LED High Performance-Scheinwerfer",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 2.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 2097.97,
      "netPrice": 1763.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-L94",
    "componentSortId": 109,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "L94",
    "name": "Wegfall Parklicht",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-L91",
    "componentSortId": 110,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "L91",
    "name": "Vorrüstung LED Heckleuchten",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": -3.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 72.59,
      "netPrice": 61.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-JW2",
    "componentSortId": 111,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "JW2",
    "name": "Deaktivierung Lampenausfallkontrolle",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 53.55,
      "netPrice": 45.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-LA1",
    "componentSortId": 112,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "LA1",
    "name": "Fernlicht-Assistent",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 402.22,
      "netPrice": 338.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-LE1",
    "componentSortId": 113,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "LE1",
    "name": "Adaptives Bremslicht",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-LV6",
    "componentSortId": 114,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "LV6",
    "name": "Vorrüstung elektr. Umfang für 3. Bremsleuchte",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 33.32,
      "netPrice": 28.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-F28",
    "componentSortId": 115,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "F28",
    "name": "Podest mit Türen",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": -9.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": -152.32,
      "netPrice": -128.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-EA5",
    "componentSortId": 116,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "EA5",
    "name": "Vorrüstung Zentralverrieglung für Aufbautüren",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 58.31,
      "netPrice": 49.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-FW1",
    "componentSortId": 117,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "FW1",
    "name": "Wegfall Fahrerhausrückwand",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": -34.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-H21",
    "componentSortId": 118,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "H21",
    "name": "Wärmed. Glas mit Bandfilter an der Frontscheibe",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-CN2",
    "componentSortId": 119,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "CN2",
    "name": "Kühlergrillrahmen in Wagenfarbe",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 145.18,
      "netPrice": 122.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-FK3",
    "componentSortId": 120,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "FK3",
    "name": "Kühlergrill verchromt",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Karosserie, Auf- und Anbauten",
    "secondLevelCategorySortId": 87,
    "priceInformation": {
      "price": 326.06,
      "netPrice": 274.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-EW6",
    "componentSortId": 121,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "EW6",
    "name": "Vorrüstung Remote Services Plus\r",
    "componentType": "SPECIAL_EQUIPMENT",
    "secondLevelCategoryName": "Connectivity Solutions",
    "secondLevelCategorySortId": 90,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-EY2",
    "componentSortId": 122,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "EY2",
    "name": "Vorrüstung für Live Traffic Information",
    "componentType": "SPECIAL_EQUIPMENT",
    "secondLevelCategoryName": "Connectivity Solutions",
    "secondLevelCategorySortId": 90,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-EY5",
    "componentSortId": 123,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "EY5",
    "name": "Mercedes-Benz Notrufsystem",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Connectivity Solutions",
    "secondLevelCategorySortId": 90,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-EY6",
    "componentSortId": 124,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "EY6",
    "name": "Pannenmanagement",
    "componentType": "SPECIAL_EQUIPMENT",
    "weight": {
      "amount": 0.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Connectivity Solutions",
    "secondLevelCategorySortId": 90,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "0-RL7",
    "componentSortId": 125,
    "codeType": "0",
    "legacyCodeType": null,
    "code": "RL7",
    "name": "Leichtmetallräder 6,5 J x 17",
    "componentType": "WHEELS",
    "weight": {
      "amount": 24.0,
      "unit": "kg"
    },
    "secondLevelCategoryName": "Felgen",
    "secondLevelCategorySortId": 12,
    "priceInformation": {
      "price": 1344.7,
      "netPrice": 1130.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  },
  {
    "id": "2-9040",
    "componentSortId": 126,
    "codeType": "2",
    "legacyCodeType": null,
    "code": "9040",
    "name": "tiefschwarz",
    "componentType": "PAINTS",
    "secondLevelCategoryName": "Lackcodes",
    "secondLevelCategorySortId": 18,
    "priceInformation": {
      "price": 0.0,
      "netPrice": 0.0,
      "currency": "EUR",
      "taxes": []
    },
    "standard": true,
    "selected": true,
    "fixed": false,
    "hidden": false,
    "pseudoCode": false,
    "rebatable": true,
    "healing": true
  }
]', '9100-XZ0', 7);

INSERT INTO order_management.contact (created_by, created_date, last_modified_by, last_modified_date, active, city,
                                      contact_type, country, email, name, postal_code, street_number, title, brand_id)
VALUES ('SYSTEM', current_timestamp, 'SYSTEM', current_timestamp, true, 'New York', 'Customer', 'USA',
        'johndoe@example.com', 'John Doe', '12345', '123 Main Street', 'Mr.', 1);

INSERT INTO order_management.delivery_location (id, created_by, created_date, last_modified_by, last_modified_date,
                                                name,
                                                active, baumuster, tos_key, brand_id)
VALUES (1, 'SYSTEM', current_timestamp, 'SYSTEM', current_timestamp, 'Ettenbeuren', true, 91013313, 'tos_key', 1);



INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-01', 1, 21, null, null, null, 1, 'b', '2023-01-01', '2023-12-31', 1, 1, 1, 2);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-04', 2, 20, null, null, null, 1, 'd', '2023-01-01', '2023-12-31', 1, 1, 1, 4);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-05', 3, 19, null, null, null, 1, 'c', '2023-01-01', '2023-12-31', 1, 1, 1, 3);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-02', 4, 18, null, null, null, 1, 'a', '2023-01-01', '2023-12-31', 1, 1, 1, 5);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-03', 5, 17, null, null, null, 1, 'e', '2023-01-01', '2023-12-31', 1, 1, 1, 6);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-01', 6, 16, null, null, null, 1, 'b', '2023-01-01', '2023-12-31', 1, 1, 1, 2);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-04', 7, 15, null, null, null, 1, 'd', '2023-01-01', '2023-12-31', 1, 1, 1, 4);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-05', 8, 14, null, null, null, 1, 'c', '2023-01-01', '2023-12-31', 1, 1, 1, 3);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-02', 9, 13, null, null, null, 1, 'a', '2023-01-01', '2023-12-31', 1, 1, 1, 5);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-03', 10, 12, null, null, null, 1, 'e', '2023-01-01', '2023-12-31', 1, 1, 1, 6);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-01', 11, 11, null, null, null, 1, 'b', '2023-01-01', '2023-12-31', 1, 1, 1, 2);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-04', 12, 10, null, null, null, 1, 'd', '2023-01-01', '2023-12-31', 1, 1, 1, 4);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-05', 13, 9, null, null, null, 1, 'c', '2023-01-01', '2023-12-31', 1, 1, 1, 3);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-02', 14, 8, null, null, null, 1, 'a', '2023-01-01', '2023-12-31', 1, 1, 1, 5);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-03', 15, 7, null, null, null, 1, 'e', '2023-01-01', '2023-12-31', 1, 1, 1, 6);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-01', 16, 6, null, null, null, 1, 'b', '2023-01-01', '2023-12-31', 1, 1, 1, 2);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-04', 17, 5, null, null, null, 1, 'd', '2023-01-01', '2023-12-31', 1, 1, 1, 4);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-05', 18, 4, null, null, null, 1, 'c', '2023-01-01', '2023-12-31', 1, 1, 1, 3);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-02', 19, 3, null, null, null, 1, 'a', '2023-01-01', '2023-12-31', 1, 1, 1, 5);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-03', 20, 2, null, null, null, 1, 'e', '2023-01-01', '2023-12-31', 1, 1, 1, 6);

INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-01', 21, 1, null, null, null, 2, 'b', '2023-01-01', '2023-12-31', 1, 1, 1, 2);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-04', 1, 20, null, null, null, 2, 'd', '2023-01-01', '2023-12-31', 1, 1, 1, 4);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-05', 2, 19, null, null, null, 2, 'c', '2023-01-01', '2023-12-31', 1, 1, 1, 3);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-02', 3, 18, null, null, null, 2, 'a', '2023-01-01', '2023-12-31', 1, 1, 1, 5);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-03', 4, 17, null, null, null, 2, 'e', '2023-01-01', '2023-12-31', 1, 1, 1, 6);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-01', 5, 16, null, null, null, 2, 'b', '2023-01-01', '2023-12-31', 1, 1, 1, 2);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-04', 6, 15, null, null, null, 2, 'd', '2023-01-01', '2023-12-31', 1, 1, 1, 4);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-05', 7, 14, null, null, null, 2, 'c', '2023-01-01', '2023-12-31', 1, 1, 1, 3);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-02', 8, 13, null, null, null, 2, 'a', '2023-01-01', '2023-12-31', 1, 1, 1, 5);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-03', 9, 12, null, null, null, 2, 'e', '2023-01-01', '2023-12-31', 1, 1, 1, 6);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-01', 10, 11, null, null, null, 2, 'b', '2023-01-01', '2023-12-31', 1, 1, 1, 2);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-04', 11, 10, null, null, null, 2, 'd', '2023-01-01', '2023-12-31', 1, 1, 1, 4);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-05', 12, 9, null, null, null, 2, 'c', '2023-01-01', '2023-12-31', 1, 1, 1, 3);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-02', 13, 8, null, null, null, 2, 'a', '2023-01-01', '2023-12-31', 1, 1, 1, 5);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-03', 14, 7, null, null, null, 2, 'e', '2023-01-01', '2023-12-31', 1, 1, 1, 6);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-01', 15, 6, null, null, null, 2, 'b', '2023-01-01', '2023-12-31', 1, 1, 1, 2);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-04', 16, 5, null, null, null, 2, 'd', '2023-01-01', '2023-12-31', 1, 1, 1, 4);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-05', 17, 4, null, null, null, 2, 'c', '2023-01-01', '2023-12-31', 1, 1, 1, 3);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-02', 18, 3, null, null, null, 2, 'a', '2023-01-01', '2023-12-31', 1, 1, 1, 5);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', '2023-06-26 16:05:04.869650', 'SYSTEM', '2023-06-26 16:05:04.869650',
        true, true, null,
        '2023-06-03', 19, 2, null, null, null, 2, 'e', '2023-01-01', '2023-12-31', 1, 1, 1, 6);

INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country,
                                          is_valid, last_validated_on, type, name, valid_from, valid_to, brand_id,
                                          configuration_id, delivery_location_id, model_id)
VALUES (nextval('master_data_id_seq'), 'SYSTEM', current_timestamp, 'SYSTEM', current_timestamp, true, true, null,
        '2023-06-03', 20, 1, '[
    {
      "countryName": "DE",
      "countryCode": "DE"
    }
  ]', null, null, 2, 'e', '2023-01-01', '2023-12-31', 1, 1, 1, 7);
INSERT INTO order_management.master_data (id, created_by, created_date, last_modified_by, last_modified_date, active,
                                          available_to_order, comment, configuration_date, discount_base_vehicle,
                                          discount_equipment, target_country, is_valid, last_validated_on, type, name,
                                          valid_from, valid_to, brand_id, configuration_id, delivery_location_id,
                                          model_id)
VALUES (nextval('master_data_id_seq'), 'anonymousUser', '2023-07-20 07:36:05.805421', 'anonymousUser',
        '2023-07-20 07:36:05.805421', true, true,
        null, '2023-07-20', 50, 50, '[
    {
      "countryName": "Germany",
      "countryCode": "080"
    }
  ]', true, '2023-07-20 07:36:05.782400', 1, null, '2023-07-20', '2023-07-20', 1, 2, 1, 8);

INSERT INTO order_management.usr (id, login, password, active, brand_id)
VALUES (1, 'BBSYSTEM_TEC_00000', '$2a$10$1khnqxXu/oS/lwaRy/Z0MecDc8pytIWnldH0W2xwLas.yLvZKiADW', true, 1);
