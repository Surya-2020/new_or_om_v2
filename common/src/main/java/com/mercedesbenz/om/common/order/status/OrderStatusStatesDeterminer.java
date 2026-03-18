package com.mercedesbenz.om.common.order.status;

import static com.mercedesbenz.om.common.order.status.StatusDefinitionFactory.getStatusDefinitions;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;

import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.entity.enumerated.TransferPath;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class OrderStatusStatesDeterminer {

  private OrderStatusStatesDeterminer() {
  }

  private static final List<StatusState> LIST_WITH_DEFAULT_STATUS_STATE = Collections
      .singletonList(StatusState.NEW_ORDER_REQUEST_RECEIVED);
  private static final Map<TransferPath, ConditionProvider> CONDITION_PROVIDER_BY_TARGET_SYSTEM = Map
      .of(TransferPath.RPA, new RpaConditionProvider(),
          TransferPath.CESAR, new CesarConditionProvider(),
          TransferPath.VAN_BDI, new VanBdiConditionProvider());

  static final List<StatusDefinition> STATUS_DEFINITIONS =
      getStatusDefinitions(CONDITION_PROVIDER_BY_TARGET_SYSTEM);

  public static List<StatusState> determineAchievedStates(Order order,
      TransferPathProvider transferPathProvider) {
    List<StatusState> result = getAchievedStates(
        new OrderWithTransferPath(order, transferPathProvider));
    return isNotEmpty(result) ? result : LIST_WITH_DEFAULT_STATUS_STATE;
  }

  private static List<StatusState> getAchievedStates(OrderWithTransferPath orderWithTransferPath) {
    return STATUS_DEFINITIONS.stream()
                             .map(statusDefinition -> statusDefinition.getStatusState(
                                 orderWithTransferPath))
                             .filter(Optional::isPresent)
                             .map(Optional::get)
                             .toList();
  }
}
