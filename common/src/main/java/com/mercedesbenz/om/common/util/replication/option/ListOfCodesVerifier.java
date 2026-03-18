package com.mercedesbenz.om.common.util.replication.option;

import com.mercedesbenz.om.common.entity.Order;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@NoArgsConstructor
class ListOfCodesVerifier extends OrderVehicleConfigurationUpdater {

  @Override
  Order execute(OptionUpdateTask task) {
    if (task.isListOfReceivedCodesEmpty()) {
      log.info("{} No options were retrieved, skipping options update in db",
          task.getCommissionNumber());
      return task.getOrder();
    } else {
      return executeNextFor(task);
    }
  }
}
