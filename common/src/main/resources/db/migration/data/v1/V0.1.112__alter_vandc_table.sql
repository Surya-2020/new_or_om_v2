DELETE
FROM order_management.failed_vandc_replication
WHERE description = 'Order not found';


ALTER TABLE order_management.failed_vandc_replication
    RENAME TO failed_vandc_message;
