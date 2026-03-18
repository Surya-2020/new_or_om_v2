package com.mercedesbenz.om.common.util.replication.option;

import com.mercedesbenz.om.common.entity.Order;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class OrderApprovedOptionsVerifier extends OrderVehicleConfigurationUpdater {

  @Override
  Order execute(OptionUpdateTask task) {
    if (task.areOrderApprovedOptionsEmpty()) {
      log.info("{} Order's options column is empty, skipping options update in db",
          task.getCommissionNumber());
      return task.getOrder();
    }
    return executeNextFor(task);
  }
}
