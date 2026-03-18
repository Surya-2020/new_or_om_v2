package com.mercedesbenz.om.common.order.status;

import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.TransferPath;
import java.util.EnumMap;
import java.util.Map;

class StatusConditions {

  private final Map<TransferPath, StatusCondition> targetSystemToStatusCondition = new EnumMap<>(
      TransferPath.class);

  static StatusConditions create() {
    return new StatusConditions();
  }

  void add(TransferPath transferPath, StatusCondition statusCondition) {
    targetSystemToStatusCondition.put(transferPath, statusCondition);
  }

  boolean isTransferPathConditionMet(OrderWithTransferPath orderWithTransferPath) {
    return getStatusCondition(orderWithTransferPath.getTransferPath())
        .check(orderWithTransferPath.order());
  }

  private StatusCondition getStatusCondition(TransferPath transferPath) {
    return targetSystemToStatusCondition
        .getOrDefault(transferPath, (Order order) -> false);
  }
}
