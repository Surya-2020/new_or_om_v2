DROP VIEW order_management.user_notification_view;

CREATE OR REPLACE VIEW order_management.user_notification_view
 AS
SELECT
    row_number() OVER () as id,A.*
  FROM
(SELECT n.brand_id,
    n.notification_type_id,
    n.notification_category,
    s.user_id,
        CASE
            WHEN n.notification_category = 2 OR n.notification_category = 4 THEN n.reference_number::integer::bigint
            ELSE 0::bigint
        END AS count,
    false AS is_read,
	s.module
   FROM order_management.notification n
     JOIN order_management.notification_setting s ON n.brand_id = s.brand_id AND n.notification_type_id = s.notification_type_id AND s.last_modified_date < n.last_modified_date
     LEFT JOIN ( SELECT user_notification.notification_type_id,
            user_notification.brand_id,
                CASE
                    WHEN user_notification.user_id IS NOT NULL THEN user_notification.user_id
                    ELSE ''::character varying
                END AS user_id,
                CASE
                    WHEN user_notification.last_modified_date IS NULL THEN now() - '1 year'::interval
                    ELSE user_notification.last_modified_date::timestamp with time zone
                END AS last_modified_date, module
           FROM order_management.user_notification) u ON u.notification_type_id = n.notification_type_id AND u.module = s.module AND u.brand_id = n.brand_id AND (u.user_id::text = ''::text OR s.user_id::text = u.user_id::text)
  WHERE (u.notification_type_id IS NULL OR u.last_modified_date < n.last_modified_date) AND (n.notification_category = ANY (ARRAY[1::bigint, 2::bigint, 4::bigint]))
UNION
 SELECT n.brand_id,
    n.notification_type_id,
    n.notification_category,
    s.user_id,
    sum(
        CASE
            WHEN n.notification_category = 3 THEN n.reference_number::integer
            ELSE 0
        END) AS count,
    false AS is_read,
	s.module
   FROM order_management.notification n
     JOIN order_management.notification_setting s ON n.brand_id = s.brand_id AND n.notification_type_id = s.notification_type_id AND s.last_modified_date < n.last_modified_date
     LEFT JOIN ( SELECT user_notification.notification_type_id,
            user_notification.brand_id,
                CASE
                    WHEN user_notification.user_id IS NOT NULL THEN user_notification.user_id
                    ELSE ''::character varying
                END AS user_id,
                CASE
                    WHEN max(user_notification.last_modified_date) IS NULL THEN now() - '1 year'::interval
                    ELSE max(user_notification.last_modified_date)::timestamp with time zone
                END AS last_modified_date, module
           FROM order_management.user_notification group by user_notification.notification_type_id,user_notification.brand_id,user_notification.user_id,module) u
           ON u.notification_type_id = n.notification_type_id AND u.module = s.module AND u.brand_id = n.brand_id AND (u.user_id::text = ''::text OR s.user_id::text = u.user_id::text)
  WHERE (u.notification_type_id IS NULL OR u.last_modified_date < n.last_modified_date) AND (n.notification_category = ANY (ARRAY[3::bigint]))
  GROUP BY n.brand_id, n.notification_type_id, n.notification_category, s.user_id, s.module) as A