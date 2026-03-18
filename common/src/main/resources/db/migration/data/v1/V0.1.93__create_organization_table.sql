CREATE TABLE IF NOT EXISTS order_management.organization
(
    id bigint NOT NULL,
    organization_level character varying(255) NOT NULL,
    selling_organization_level character varying(255) NOT NULL,
    policy_url  character varying(255) ,
    CONSTRAINT organization_pkey PRIMARY KEY (id)
);
 

INSERT INTO order_management.organization
values (1, 'DE', 'MB HQ Direct Sales', 'https://www.mercedes-benz.de/passengercars/content-pool/tool-pages/legal/copyright.html'),
(2, 'GB', 'MOC Direct Sales', 'https://www.mercedes-benz.co.uk/passengercars/content-pool/tool-pages/legal/legal-notice.html'); 

