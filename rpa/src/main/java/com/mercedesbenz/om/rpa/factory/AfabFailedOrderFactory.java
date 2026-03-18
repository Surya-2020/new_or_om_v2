package com.mercedesbenz.om.rpa.factory;

import com.mercedesbenz.om.common.entity.AfabFailedOrder;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.QueueType;
import java.util.Optional;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;

public class AfabFailedOrderFactory {

  public static AfabFailedOrder getFailedOrderFor(Exception e, QueueType queueType, Order order) {
    return AfabFailedOrder.builder()
                          .description(getDescriptionOf(e))
                          .orderId(order.getId())
                          .type(queueType)
                          .commissionNumber(order.getNumber())
                          .build();
  }

  private static String getDescriptionOf(Exception e) {
    return Optional.of(e)
                   .map(Exception::getMessage)
                   .filter(StringUtils::isNotEmpty)
                   .orElse(Strings.EMPTY);
  }

  private AfabFailedOrderFactory() {
  }
}
