alter table order_management.order add column init_order_configuration json;
alter table order_management.order add column approved_configuration json;

update order_management.order
set approved_configuration =
    case when order_old_options is null
        then vehicle_configuration
        else jsonb_set(vehicle_configuration::jsonb, '{vehicleConfigurationEquipments}', order_old_options::jsonb)::json
    end;

alter table order_management.order drop column order_old_options;