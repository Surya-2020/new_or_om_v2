package com.mercedesbenz.om.rpa.service;

import com.mercedesbenz.om.common.entity.OrderStatus;
import com.mercedesbenz.om.common.enumeration.QueueType;
import java.time.Duration;
import java.time.Instant;
import org.slf4j.Logger;


public class TaskExecutionLogger {

  private final Logger log;
  private final String commissionNumber;
  private final QueueType queueType;
  private final Instant startOfTaskExecution = Instant.now();

  private TaskExecutionLogger(Logger log, String commissionNumber, QueueType queueType) {
    this.log = log;
    this.commissionNumber = commissionNumber;
    this.queueType = queueType;
  }

  public static TaskExecutionLogger of(Logger log, OrderTask orderTask) {
    return new TaskExecutionLogger(log, orderTask.getCommissionNumber(),
        orderTask.getProcessingType());
  }

  public void logExecutionStart() {
    log.info("{} Started processing - {} . . .", commissionNumber, queueType);
  }

  public void logExecutionEnd(OrderStatus status) {
    log.info("{} Updated data in db, status set to {} and description to {}",
        commissionNumber, status.getCode(), status.getDescription());
    Duration durationOffTask = Duration.between(startOfTaskExecution, Instant.now());
    log.info("{} {} task execution time={}", commissionNumber, queueType,
        durationOffTask.getSeconds());
    log.info("{} End processing - {}  . . .", commissionNumber, queueType);
  }
}
