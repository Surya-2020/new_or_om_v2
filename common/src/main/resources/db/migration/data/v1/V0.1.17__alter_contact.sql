alter table order_management.contact
    add column email_recipient_for jsonb not null default '[]';