package com.mercedesbenz.om.common.util.replication.option;

import static java.util.Objects.isNull;

import com.mercedesbenz.om.common.entity.Order;

abstract class OrderVehicleConfigurationUpdater {


  private OrderVehicleConfigurationUpdater next;

  static OrderVehicleConfigurationUpdater get(OrderVehicleConfigurationUpdater first,
      OrderVehicleConfigurationUpdater... chain) {

    OrderVehicleConfigurationUpdater head = first;
    for (OrderVehicleConfigurationUpdater nextInChain : chain) {
      head.next = nextInChain;
      head = nextInChain;
    }
    return first;
  }

  abstract Order execute(OptionUpdateTask task);

  Order executeNextFor(OptionUpdateTask task) {
    return isNull(next)
        ? task.getOrder()
        : next.execute(task);
  }

}
