DROP INDEX IF EXISTS order_management.idx_order_active_metadata_date;

CREATE INDEX idx_order_active_is_aoc_metadata ON order_management."order"(active, is_aoc_trigger_eligible) 
WHERE metadata IS NOT NULL;
