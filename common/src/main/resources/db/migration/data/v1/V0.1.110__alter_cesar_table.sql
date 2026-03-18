ALTER TABLE IF EXISTS order_management.cesar_replication_data
    ADD COLUMN primary_status varchar(50),
    ADD COLUMN idr_indicator  varchar(5);
