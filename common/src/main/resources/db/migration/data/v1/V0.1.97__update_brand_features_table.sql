ALTER SEQUENCE brand_features_id_seq RENAME TO brand_additional_info_id_seq;

ALTER TABLE IF EXISTS order_management.brand_features RENAME CONSTRAINT
    brand_features_pkey TO brand_additional_info_pkey;

ALTER TABLE IF EXISTS order_management.brand_features RENAME CONSTRAINT
    brand_features_brand_id_key TO brand_additional_info_brand_id_key;

ALTER TABLE IF EXISTS order_management.brand_features RENAME CONSTRAINT
    brand_features_brand_fk TO brand_additional_info_brand_fk;

ALTER TABLE IF EXISTS order_management.brand_features RENAME to brand_additional_info;



