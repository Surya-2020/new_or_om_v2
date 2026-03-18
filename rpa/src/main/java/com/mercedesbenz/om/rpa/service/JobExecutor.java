package com.mercedesbenz.om.rpa.service;

import static com.mercedesbenz.om.common.util.OmConstants.PROCESS_RPA;
import static com.mercedesbenz.om.common.util.OmConstants.RPA_NAME;
import static com.mercedesbenz.om.common.util.OmConstants.TYPE_ORDER;

import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.QueueType;
import com.mercedesbenz.om.common.repository.FailedOrderRepository;
import com.mercedesbenz.om.common.service.OrderService;
import com.mercedesbenz.om.common.util.LogUtil;
import com.mercedesbenz.om.rpa.factory.AfabFailedOrderFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobExecutor {

  private final OrderService orderService;
  private final OrderTaskExecutor taskExecutor;
  private final FailedOrderRepository failedOrderRepository;

  public void execute(OrderJob job) {
    Long orderId = job.getOrderId();
    JobName jobName = job.getName();
    log.info("[Job name = {}] Started order {} job . . .", jobName, job.getJobTypeString());
    Order order = orderService.findById(orderId);
    initializeTagsFor(order, job.getJobTypeString());
    OrderTask task = job.createTask(order);
    try {
      execute(task);
    } catch (Exception e) {
      log.warn("Failed to process order {}. Error: {}", e.getMessage(), job.getJobTypeString(), e);
      order.setLastModifiedBy(RPA_NAME);
      orderService.setStatusAndSave(order);
      storeFailedQueueTask(e, job.getQueueType(), order);
    } finally {
      LogUtil.clearTags();
    }
    log.info("[Job name = {}] Ended order {} job . . .", jobName, job.getJobTypeString());
  }

  private static void initializeTagsFor(Order order, String subProcess) {
    LogUtil.initializeTags(
        String.valueOf(order.getId()),
        order.getExternalReferenceNumber(),
        order.getBrand()
             .getId(),
        PROCESS_RPA,
        subProcess,
        TYPE_ORDER
    );
  }

  private void storeFailedQueueTask(Exception e, QueueType queueType, Order order) {
    failedOrderRepository.save(AfabFailedOrderFactory.getFailedOrderFor(e, queueType, order));
  }

  private void execute(OrderTask task) {
    taskExecutor.execute(task);
    LogUtil.logEnd();
  }
}
