alter table if exists order_management.brand
    add column plausibility_rules boolean default false;

update order_management.brand b
set plausibility_rules = true
where b.name = 'Hymer';
