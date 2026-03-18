alter table if exists order_management.bulk_order_master
    drop column counter;

alter table if exists order_management.bulk_order_master
    drop constraint brand_id_uc ;
    
alter table if exists order_management.bulk_order_master
    add column is_active boolean ;

alter table if exists order_management.bulk_order_master
    add column is_buildability_log boolean ; 
    
alter table if exists order_management.bulk_order_master
    add column is_orderplacement_log boolean ; 
    
alter table if exists order_management.bulk_order_details
    add column is_active boolean ;

alter table if exists order_management.bulk_order_details
    add column order_status varchar(255) ;

alter table if exists order_management.bulk_order_details
    add column order_ids jsonb default '[]';