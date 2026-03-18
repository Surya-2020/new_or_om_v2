CREATE TABLE IF NOT EXISTS order_management.nst_mapping
(
    id bigserial NOT NULL,
    real_nst character varying(255) NOT NULL,
    dummy_nst character varying(255) NOT NULL,
	created_by              varchar(255) NOT NULL,
    created_date            timestamp NOT NULL,
    last_modified_by        varchar(255),
    last_modified_date      timestamp NOT NULL,
    brand_id                bigint NOT NULL,
    CONSTRAINT nst_mapping_pkey PRIMARY KEY (id),
	CONSTRAINT nst_mappings_brand_fk
        foreign key (brand_id)
        references order_management.brand (id) match simple
        on update no action
        on delete no action
); 