alter table if exists order_management.delivery_plan
    alter column saved_date type timestamp using saved_date::timestamp;
alter table if exists order_management.delivery_plan
    alter column submitted_date type timestamp using submitted_date::timestamp;
alter table if exists order_management.delivery_plan
    alter column approval_date type timestamp using approval_date::timestamp;
alter table if exists order_management.delivery_plan
    alter column changed_date type timestamp using changed_date::timestamp;