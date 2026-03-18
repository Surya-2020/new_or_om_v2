alter table if exists order_management.order_confirmation_request
rename afab_sent_count  to afab_retry_count;

alter table if exists order_management.order_confirmation_request
rename delas_sent_count  to delas_retry_count;

alter table if exists order_management.order_confirmation_request
rename cusmes_sent_count  to cusmes_retry_count;