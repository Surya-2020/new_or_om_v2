package com.mercedesbenz.om.common.order.status;

import static java.util.Objects.nonNull;

import com.mercedesbenz.om.common.entity.Order;

class DeliveryDateChangeChecker {

  private DeliveryDateChangeChecker() {
  }

  static boolean hasDeliveryDateChanged(Order order) {
    var oldDeliveryDate = order.getOldDeliveryDateQuota();
    var newDeliveryDate = order.getDeliveryDateQuota();
    return nonNull(oldDeliveryDate) && nonNull(newDeliveryDate)
        && (oldDeliveryDate.getMonthValue() != newDeliveryDate.getMonthValue()
        || oldDeliveryDate.getYear() != newDeliveryDate.getYear());
  }

}
