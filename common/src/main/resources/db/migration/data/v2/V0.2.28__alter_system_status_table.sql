TRUNCATE TABLE order_management.system_status;

ALTER TABLE order_management.system_status
    DROP COLUMN module_name,
    DROP COLUMN feature_name,
    DROP COLUMN is_available,
    DROP COLUMN error_message;

ALTER TABLE order_management.system_status
    ADD COLUMN start_datetime TIMESTAMPTZ NOT NULL,
    ADD COLUMN end_datetime TIMESTAMPTZ NOT NULL,
    ADD COLUMN downtime_prior_message varchar(500) NOT NULL,
    ADD COLUMN downtime_message varchar(500) NOT NULL,
    ADD COLUMN prior_notice_hours int NOT NULL;


