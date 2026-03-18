CREATE TABLE IF NOT EXISTS order_management.brand_features
(
    id                      bigserial not null,
    created_by              varchar(255) NOT NULL,
    created_date            timestamp NOT NULL,
    last_modified_by        varchar(255) NOT NULL,
    last_modified_date      timestamp NOT NULL,
    brand_id                bigint UNIQUE NOT NULL,
	order_transmission_enabled boolean NOT NULL,
	primary key (id)
);

ALTER TABLE IF EXISTS order_management.brand_features
    DROP CONSTRAINT IF EXISTS brand_features_brand_fk;

ALTER TABLE IF EXISTS order_management.brand_features
    ADD CONSTRAINT brand_features_brand_fk FOREIGN KEY (brand_id)
    REFERENCES order_management.brand (id) MATCH SIMPLE
    ON UPDATE NO ACTION
    ON DELETE NO ACTION
    NOT VALID;