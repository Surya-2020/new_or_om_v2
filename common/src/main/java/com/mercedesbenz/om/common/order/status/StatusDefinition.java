package com.mercedesbenz.om.common.order.status;

import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import java.util.Optional;

class StatusDefinition {

  private final StatusState statusState;
  private final StatusConditions statusConditions;

  private StatusDefinition(StatusConditions statusConditions, StatusState statusState) {
    this.statusConditions = statusConditions;
    this.statusState = statusState;
  }

  static StatusDefinition createOf(StatusState statusState, StatusConditions statusConditions) {
    return new StatusDefinition(statusConditions, statusState);
  }

  boolean isStatusConditionMet(OrderWithTransferPath orderWithTransferPath) {
    return statusConditions.isTransferPathConditionMet(orderWithTransferPath);
  }

  Optional<StatusState> getStatusState(OrderWithTransferPath orderWithTransferPath) {
    return isStatusConditionMet(orderWithTransferPath) ? Optional.of(statusState) : Optional.empty();
  }

}
