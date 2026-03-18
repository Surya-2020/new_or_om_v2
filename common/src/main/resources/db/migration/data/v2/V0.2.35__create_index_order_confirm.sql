CREATE INDEX idx_order_active_metadata_date ON order_management."order"(active, replication_timestamp) 
WHERE metadata IS NOT NULL;