package com.mercedesbenz.om.rpa.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.enumeration.QueueType;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;

class TaskExecutionLoggerTest {

  @Test
  void should_logExecutionStart() {
    // given
    Logger log = mock(Logger.class);
    TaskExecutionLogger taskExecutionLogger = TaskExecutionLogger
        .of(log, OrderTask.of(JobName.AMEND_ALPHA, getAfabOrderQueue(), getOrder()));
    // when
    taskExecutionLogger.logExecutionStart();
    // then
    verify(log).info("{} Started processing - {} . . .", "123", QueueType.CREATION);
  }

  @Test
  void should_logExecutionEnd() {
    // given
    Logger log = mock(Logger.class);
    TaskExecutionLogger taskExecutionLogger = TaskExecutionLogger
        .of(log, OrderTask.of(JobName.AMEND_ALPHA, getAfabOrderQueue(), getOrder()));
    // when
    taskExecutionLogger.logExecutionEnd(OrderStatus.builder()
                                                   .code("code")
                                                   .description("desc")
                                                   .build());
    // then
    verify(log).info("{} Updated data in db, status set to {} and description to {}",
        "123", "code", "desc");
    verify(log).info(eq("{} {} task execution time={}"), eq("123"), eq(QueueType.CREATION), any());
    verify(log).info("{} End processing - {}  . . .", "123", QueueType.CREATION);
  }

  private static Order getOrder() {
    return Order.builder()
                .number("123")
                .build();
  }

  private static AfabOrderQueue getAfabOrderQueue() {
    return AfabOrderQueue.builder()
                         .type(QueueType.CREATION)
                         .build();
  }
}
