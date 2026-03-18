INSERT INTO order_management.role (id, name)
VALUES
    (16, 'OR_READ_MDS_PORT_INT'),
    (17, 'OR_WRITE_MDS_PORT_INT'),
    (18, 'OR_READ_MDS_PORT_EXT'),
    (19, 'OR_WRITE_MDS_PORT_EXT');

INSERT INTO order_management.permission (id, name)
VALUES
    (15, 'OR_MP_INT_USER'),
    (16, 'OR_MP_INT_RENTAL_USER'),
    (17, 'OR_MP_SUPPORT'),
    (18, 'OR_MP_RENTAL_USER'),
    (19, 'OR_MP_EXT_USER'),
    (20, 'OR_MANAGEMENT_USER');

INSERT INTO order_management.role_permission (permission_id, role_id)
VALUES
    (15, 16),
    (15, 17),
    (15, 18),
    (16, 16),
    (16, 17),
    (16, 18),
    (17, 18),
    (18, 18),
    (19, 18),
    (19, 19),
    (20, 6);
