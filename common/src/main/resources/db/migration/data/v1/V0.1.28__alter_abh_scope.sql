alter table if exists order_management.abh_scope
        drop column bodybuilder_id,
        drop column bodybuilder_name,
        add column abh_id varchar(20),
        add column abh_name varchar(255);
