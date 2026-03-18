alter table order_management.afab_order_queue
    drop column created_date,
    add column created_date timestamp without time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    add column last_modified_by character varying(255) COLLATE pg_catalog."default" NOT NULL DEFAULT 'SYSTEM'::character varying,
    add column created_by character varying(255) COLLATE pg_catalog."default" NOT NULL DEFAULT 'SYSTEM'::character varying,
    add column last_modified_date timestamp without time zone NOT NULL DEFAULT CURRENT_TIMESTAMP;

alter table order_management.export_header_mapping
    add column created_date timestamp without time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    add column last_modified_by character varying(255) COLLATE pg_catalog."default" NOT NULL DEFAULT 'SYSTEM'::character varying,
    add column created_by character varying(255) COLLATE pg_catalog."default" NOT NULL DEFAULT 'SYSTEM'::character varying,
    add column last_modified_date timestamp without time zone NOT NULL DEFAULT CURRENT_TIMESTAMP;

alter table order_management.organization 
    add column created_date timestamp without time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    add column last_modified_by character varying(255) COLLATE pg_catalog."default" NOT NULL DEFAULT 'SYSTEM'::character varying,
    add column created_by character varying(255) COLLATE pg_catalog."default" NOT NULL DEFAULT 'SYSTEM'::character varying,
    add column last_modified_date timestamp without time zone NOT NULL DEFAULT CURRENT_TIMESTAMP;

alter table order_management.plant
    drop column created_date,
    add column created_date timestamp without time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    add column last_modified_by character varying(255) COLLATE pg_catalog."default" NOT NULL DEFAULT 'SYSTEM'::character varying,
    add column created_by character varying(255) COLLATE pg_catalog."default" NOT NULL DEFAULT 'SYSTEM'::character varying,
    add column last_modified_date timestamp without time zone NOT NULL DEFAULT CURRENT_TIMESTAMP;

alter table order_management.steering_code 
    add column created_date timestamp without time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    add column last_modified_by character varying(255) COLLATE pg_catalog."default" NOT NULL DEFAULT 'SYSTEM'::character varying,
    add column created_by character varying(255) COLLATE pg_catalog."default" NOT NULL DEFAULT 'SYSTEM'::character varying,
    add column last_modified_date timestamp without time zone NOT NULL DEFAULT CURRENT_TIMESTAMP;
