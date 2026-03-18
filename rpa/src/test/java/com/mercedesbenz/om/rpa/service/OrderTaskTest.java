package com.mercedesbenz.om.rpa.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.QueueType;
import org.junit.jupiter.api.Test;

class OrderTaskTest {

  @Test
  void should_create() {
    // given
    JobName jobName = JobName.AMEND_ALPHA;
    AfabOrderQueue orderQueue = new AfabOrderQueue();
    orderQueue.setType(QueueType.CREATION);
    Order order = new Order();
    // when
    OrderTask result = OrderTask.of(jobName, orderQueue, order);
    // then
    assertNotNull(result);
    assertEquals(jobName, result.getJobName());
    assertEquals(QueueType.CREATION, result.getProcessingType());
    assertEquals(order, result.getOrder());
  }

  @Test
  void should_getProcessingType() {
    // given
    JobName jobName = JobName.AMEND_ALPHA;
    AfabOrderQueue orderQueue = new AfabOrderQueue();
    orderQueue.setType(QueueType.FULL_REPLICATION);
    Order order = new Order();
    // when
    OrderTask result = OrderTask.of(jobName, orderQueue, order);
    // then
    assertEquals(QueueType.FULL_REPLICATION, result.getProcessingType());
  }

  @Test
  void should_checkIfStandardAmendment() {
    // given
    JobName jobName = JobName.AMEND_ALPHA;
    AfabOrderQueue orderQueue = new AfabOrderQueue();
    orderQueue.setType(QueueType.AMENDMENT);
    Order order = new Order();
    OrderTask orderTask = OrderTask.of(jobName, orderQueue, order);
    // when
    boolean result = orderTask.isStandardAmendment();
    // then
    assertTrue(result);
  }

  @Test
  void should_checkIfEnhancedAmendment() {
    // given
    JobName jobName = JobName.AMEND_ALPHA;
    AfabOrderQueue orderQueue = new AfabOrderQueue();
    orderQueue.setType(QueueType.ENHANCED_AMENDMENT);
    Order order = new Order();
    OrderTask orderTask = OrderTask.of(jobName, orderQueue, order);
    // when
    boolean result = orderTask.isEnhancedAmendment();
    // then
    assertTrue(result);
  }
}
