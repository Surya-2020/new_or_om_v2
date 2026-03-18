package com.mercedesbenz.om.rpa.service;

import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.QueueType;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public class OrderJob {

  @Getter
  private JobName name;
  private AfabOrderQueue orderQueue;

  public QueueType getQueueType() {
    return orderQueue.getType();
  }

  public String getJobTypeString() {
    return getQueueType().name();
  }

  public Long getOrderId() {
    return orderQueue.getOrderId();
  }

  public OrderTask createTask(Order order) {
    return OrderTask.of(name, orderQueue, order);
  }

}
