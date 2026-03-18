insert into order_management.order_status (
	id,
	created_by,
	created_date,
	last_modified_by,
	last_modified_date,
	active,
	code,
	description,
	external_description,
	color,
	state,
	external_color)
values(
	14,
	'SYSTEM',
	'2023-10-30 18:27:10.866057',
	'SYSTEM',
	'2023-10-30 18:27:10.866057',
	true,
	1000,
	'Order sent to AFAB',
	'New order request received',
	'EARLGREY',
	'EARLGREY_ORDER_SENT_TO_AFAB',
	'GREY'
)
on conflict (id) do nothing