package com.mercedesbenz.om.rpa.service;

import com.mercedesbenz.om.common.dto.rpa.RpaResult;
import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.entity.Brand;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.BrandName;
import com.mercedesbenz.om.common.repository.AfabOrderQueueRepository;
import com.mercedesbenz.om.rpa.factory.OrderQueueTaskFactory;
import com.mercedesbenz.om.rpa.manager.BaseManager;
import com.mercedesbenz.om.rpa.script.ScriptExecutables;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderTaskExecutor {

  private static final int FIRST_ELEMENT_INDEX = 0;
  private final List<OrderProcessComponentsFactory<? extends RpaResult>> listOfFactories;
  private final AfabOrderQueueRepository afabOrderQueueRepository;
  @Value("${afab.replication.task.delay-in-minutes}")
  private Integer replicationTaskDelayInMinutes;

  private static TaskExecutionLogger getTaskExecutionLoggerFor(OrderTask orderTask) {
    return TaskExecutionLogger.of(log, orderTask);
  }

  public void execute(OrderTask orderTask) {
    TaskExecutionLogger taskExecutionLogger = getTaskExecutionLoggerFor(orderTask);
    taskExecutionLogger.logExecutionStart();

    OrderProcessComponentsFactory<? extends RpaResult> factory = getFactoryFor(orderTask);

    Order order = orderTask.getOrder();
    AfabInput input = factory.createInput(order);
    BaseManager manager = factory.createManager(orderTask);
    ScriptExecutables executables = manager.getScriptExecutablesFor(input);
    factory.createScript()
           .executeWith(executables)
           .ifPresent((output) -> {
             PostProcessingTask orderStatusUpdate = factory.createOrderStatusUpdate();
             orderStatusUpdate.execute(order, output);
           });
    if (orderTask.isTransferTask()) {
      postTransferTaskFor(order);
    }
    taskExecutionLogger.logExecutionEnd(order.getStatus());
  }

  private void postTransferTaskFor(Order order) {
    if (isStatusReplicationAllowedFor(order)) {
      AfabOrderQueue replicationTask = OrderQueueTaskFactory
          .createStatusReplicationTaskOf(order, replicationTaskDelayInMinutes);
      afabOrderQueueRepository.save(replicationTask);
    }
  }

  private static boolean isStatusReplicationAllowedFor(Order order) {
    String sixtBrandName = BrandName.SIXT.name();
    Brand brand = order.getBrand();
    return !sixtBrandName.equalsIgnoreCase(brand.getName());
  }

  private boolean hasOneElement(
      List<OrderProcessComponentsFactory<? extends RpaResult>> filteredFactories) {
    return filteredFactories.size() == 1;
  }

  private OrderProcessComponentsFactory<? extends RpaResult> getFactoryFor(
      final OrderTask orderTask) {
    List<OrderProcessComponentsFactory<? extends RpaResult>> filteredFactories = findFactoryFor(
        orderTask);
    if (hasOneElement(filteredFactories)) {
      return filteredFactories.get(FIRST_ELEMENT_INDEX);
    } else {
      throw new UnsupportedOperationException(
          "Cannot find component factory for orderTask=" + orderTask.getJobName());
    }
  }

  private List<OrderProcessComponentsFactory<? extends RpaResult>> findFactoryFor(
      OrderTask orderTask) {
    return listOfFactories.stream()
                          .filter(factory -> factory.isFor(orderTask))
                          .toList();
  }
}
