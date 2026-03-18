alter table order_management.brand
drop column organization_level;

alter table order_management.brand
drop column selling_organization_level;

alter table order_management.brand
add column organization_id bigint;

ALTER TABLE order_management.brand
 ADD CONSTRAINT brand_organization_fk FOREIGN KEY (organization_id)
        REFERENCES order_management.organization (id) MATCH SIMPLE
        ON UPDATE NO ACTION
        ON DELETE NO ACTION;

update order_management.brand
set organization_id =1
where name in ('Knaus', 'Hymer', 'Kabe', 'BWFPS', 'Eura Mobil', 'Sixt', 'Tremonia', 'MBAM');

update order_management.brand
set organization_id =2
where name in ('Radius','Global');
