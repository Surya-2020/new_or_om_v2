ALTER TABLE order_management.order_amendment
    ALTER COLUMN external_order_id DROP NOT NULL;
    
ALTER TABLE order_management.order_amendment
    ALTER COLUMN amendment_session_id DROP NOT NULL;