INSERT INTO order_management.order_originator(
    id,
	created_by,
	created_date,
	last_modified_by,
	last_modified_date,
	active,
	code,
	description
)
VALUES (
    4,
	'SYSTEM',
	current_date,
	'SYSTEM',
	current_date,
	true,
	'Data Migration',
	'Data migration from old application'
);