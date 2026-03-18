package com.mercedesbenz.om.rpa.factory;

import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.QueueType;

public class OrderQueueTaskFactory {

  private static final long PRIORITY_ONE = 1L;

  public static AfabOrderQueue createStatusReplicationTaskOf(Order order, Integer delayInMinutes) {
    return AfabOrderQueue.builder()
                         .type(QueueType.STATUS_REPLICATION)
                         .orderId(order.getId())
                         .priority(PRIORITY_ONE)
                         .executionDelayInMinutes(delayInMinutes)
                         .build();
  }

  private OrderQueueTaskFactory() {
  }
}
