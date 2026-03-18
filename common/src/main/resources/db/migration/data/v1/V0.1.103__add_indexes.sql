CREATE INDEX vandc_data_commission_number_idx
    ON order_management.vandc_data (commission_number);

CREATE INDEX cesar_response_data_commission_number_idx
    ON order_management.cesar_response_data (commission_number);

CREATE INDEX cesar_replication_data_commission_number_idx
    ON order_management.cesar_replication_data (commission_number);
