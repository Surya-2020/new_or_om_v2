package com.mercedesbenz.om.common.util.replication.option;

import com.mercedesbenz.om.common.dto.bbc.VehicleConfigurationEquipmentDto;
import com.mercedesbenz.om.common.entity.Order;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class ApprovedConfigurationApplier extends OrderVehicleConfigurationUpdater {

  private static List<VehicleConfigurationEquipmentDto> getVehicleConfigurationEquipments(
      OptionUpdateTask task) {
    Order order = task.getOrder();
    return new ArrayList<>(order.getApprovedOptions());
  }

  @Override
  Order execute(OptionUpdateTask task) {
    Order order = task.getOrder();
    task.setVehicleConfiguration(order.getVehicleConfiguration().getVehicleConfigurationEquipments());
    order.getVehicleConfiguration()
         .setVehicleConfigurationEquipments(getVehicleConfigurationEquipments(task));
    return executeNextFor(task);
  }
}
