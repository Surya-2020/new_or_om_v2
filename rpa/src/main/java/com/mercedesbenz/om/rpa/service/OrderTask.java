package com.mercedesbenz.om.rpa.service;

import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.QueueType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderTask {

  @Getter
  private final JobName jobName;
  private AfabOrderQueue orderQueue;
  @Getter
  private final Order order;

  public static OrderTask of(JobName jobName, AfabOrderQueue orderQueue, Order order) {
    return new OrderTask(jobName, orderQueue, order);
  }

  public QueueType getProcessingType() {
    return orderQueue.getType();
  }

  public boolean isStandardAmendment() {
    return getProcessingType().isStandardAmendment();
  }

  public boolean isEnhancedAmendment() {
    return getProcessingType().isEnhancedAmendment();
  }

  public Brand getBrand() {
    return order.getBrand();
  }

  public String getCommissionNumber() {
    return order.getNumber();
  }

  public boolean isCreationsTask() {
    return QueueType.CREATION.equals(getProcessingType());
  }

  public String getBrandName() {
    return getBrand().getName();
  }

  public boolean isFullReplicationTask() {
    return QueueType.FULL_REPLICATION.equals(getProcessingType());
  }

  public boolean isStatusReplicationTask() {
    return QueueType.STATUS_REPLICATION.equals(getProcessingType());
  }

  public boolean isTransferTask() {
    return isCreationsTask() || isStandardAmendment() || isEnhancedAmendment();
  }
}
