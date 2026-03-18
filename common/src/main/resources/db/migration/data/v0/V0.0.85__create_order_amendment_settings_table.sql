CREATE TABLE IF NOT EXISTS order_management.order_amendment_settings
(
    id bigserial NOT NULL,
    created_by character varying(255) COLLATE pg_catalog."default" NOT NULL,
    created_date timestamp without time zone NOT NULL,
    last_modified_by character varying(255) COLLATE pg_catalog."default" NOT NULL,
    last_modified_date timestamp without time zone NOT NULL,
    brand_id bigint NOT NULL,
    delta_weight_change boolean NOT NULL,
    color_code_change boolean NOT NULL,
    options_code_change boolean NOT NULL,
    configuration_freeze_point integer NOT NULL,
    external_order_id_change boolean NOT NULL,
    customer_info_freeze_point integer NOT NULL,
    nst_change boolean NOT NULL,
    steering_change boolean NOT NULL,
    wheelbase_change boolean NOT NULL,
    type_freeze_point integer NOT NULL,
    CONSTRAINT order_amendment_settings_pkey PRIMARY KEY (id),
    CONSTRAINT order_amendment_settings_brand_id_key UNIQUE (brand_id),
    CONSTRAINT order_amendment_settings_brand_fk FOREIGN KEY (brand_id)
        REFERENCES order_management.brand (id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION
        NOT VALID
);

INSERT INTO order_management.order_amendment_settings (created_by, created_date,
	last_modified_by, last_modified_date, brand_id, delta_weight_change,
	color_code_change, options_code_change, configuration_freeze_point,
	external_order_id_change, customer_info_freeze_point, nst_change,
	steering_change, wheelbase_change, type_freeze_point)
SELECT 'SYSTEM', CURRENT_TIMESTAMP, 'SYSTEM', CURRENT_TIMESTAMP, b.id, false,
false, false, -14,
false, -14, false,
false, false, -14
FROM order_management.brand b
WHERE NOT EXISTS (
    SELECT 1
    FROM order_management.order_amendment_settings oas
    WHERE oas.brand_id = b.id
);