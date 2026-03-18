alter table if exists order_management.vandc_data
    add column assignment_country             varchar(255),
    add column change_dispositive_prodDate    varchar(255),
    add column latest_creation_invoice_date   varchar(255),
    add column assembly_status_date           varchar(255),
    add column factory_delivery_start_date    varchar(255),
    add column total_bodymounting_weight      varchar(255),
    add column production_number              varchar(255),
    add column takeover_date                  varchar(255),
    add column vehicle_reg_document_no        varchar(255),
    add column vehicle_reg_document_sent_date varchar(255),
    add column dcb_leasing_state              varchar(255);
