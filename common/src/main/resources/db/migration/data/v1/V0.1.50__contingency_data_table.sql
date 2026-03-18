CREATE TABLE order_management.contingency_data
(
    id                      		bigserial NOT NULL,
    master_data_id                  bigint,
    deal_number               		varchar(255),
    model               			varchar(255),
    baumuster               		varchar(255),
    nst               				varchar(255),
    valid_from               		date,
    valid_to               			date,
    expected_no_vehicles            bigint,
    context							json,
    base_price						json,
    local_price						json,
    options							json,
    dealer_fitted_options			json,
    gc_approval_numbers				json,
    customer_info					json,
    allocations						json,
    created_by              		varchar(255) NOT NULL,
    created_date            	    timestamp NOT NULL,
    last_modified_by        	    varchar(255),
    last_modified_date      		timestamp NOT NULL
);
