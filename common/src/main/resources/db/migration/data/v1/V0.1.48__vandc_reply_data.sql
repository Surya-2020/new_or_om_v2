CREATE TABLE order_management.vanbdi_reply_data
(
    id                      						bigserial NOT NULL,
	orderid                                         varchar(255),
	baumuster                                       varchar(255),
	toskey                                          varchar(255),
	command                                         varchar(255),
	commissionnumber                                varchar(255),
	statusbpp                                       varchar(255),
	statusmpp                                       varchar(255),
	workbox                                         varchar(255),
	booking                                         varchar(255),
	returncode                                      varchar(255),
	versionnumber                                   varchar(255),
	confirmedproductionmonth                        varchar(255),
	languagecode                                    varchar(255),
	plantid                                         varchar(255),
	notamendable                                    varchar(255),
	afabmessage                                     json,
	customernumber                                  varchar(255),
	consumingmarket                                 varchar(255),
	totalbodymountingweight                         varchar(255),
	totalbodymountingweighttype                     varchar(255),
	dispositiveequalsproductive                     boolean,
	reject                                          varchar(255),
	confirmedproductiondate                         varchar(255),
	orderconfigequipments                           json
);

alter table if exists order_management.vanbdi_reply_data
    add constraint vanbd_reply_data_pkey
        primary key (id);