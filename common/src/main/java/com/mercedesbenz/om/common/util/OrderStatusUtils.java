package com.mercedesbenz.om.common.util;

import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class OrderStatusUtils {

  public static OrderStatus defaultOrderStatus() {
    return OrderStatus.builder()
                      .state(StatusState.NEW_ORDER_REQUEST_RECEIVED)
                      .active(true)
                      .build();
  }

  private OrderStatusUtils() {
  }
}
