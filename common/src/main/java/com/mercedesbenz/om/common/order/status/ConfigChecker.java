package com.mercedesbenz.om.common.order.status;

import static com.mercedesbenz.om.common.order.option.OptionPicker.filterVisibleCodes;

import com.mercedesbenz.om.common.entity.Order;
import java.util.HashSet;

class ConfigChecker {

  private ConfigChecker() {
  }

  static boolean areOptionsAndApprovedOptionsNotEqual(Order order) {
    return !new HashSet<>(filterVisibleCodes(order.getOptions()))
        .equals(new HashSet<>(filterVisibleCodes(order.getApprovedOptions())));
  }
}
