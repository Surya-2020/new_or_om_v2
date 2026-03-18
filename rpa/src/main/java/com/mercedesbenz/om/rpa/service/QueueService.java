package com.mercedesbenz.om.rpa.service;

import com.mercedesbenz.om.common.entity.enumerated.StatusState;
import com.mercedesbenz.om.common.repository.AfabOrderQueueRepository;
import com.mercedesbenz.om.common.service.BrandService;
import java.util.List;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class QueueService {

  private static final List<String> RETRYABLE_AMENDMENT_STATUS_STATES = Stream
      .of(StatusState.CREATION_REQUEST_SENT, StatusState.TRANSMISSION_FAILED)
      .map(Enum::toString)
      .toList();
  private final AfabOrderQueueRepository afabOrderQueueRepository;
  private final QueTaskService queTaskService;
  private final BrandService brandService;


  @Value("${afab.replication.task.autocreation}")
  private Boolean isReplicationAutoCreationOn;

  @Scheduled(cron = "${schedule.queue-update-cron}", zone = "CET")
  public void updateQueryWithReplicationOrders() {
    if (isReplicationTaskAutoCreationOn()) {
      log.info("Replication task auto creation is in execution.");
      afabOrderQueueRepository.addOrdersForReplication();
      log.info("Replication task auto creation done.");
    } else {
      log.info("Replication task auto creation is turned off for this environment.");
    }
  }

  @Scheduled(cron = "${schedule.retry-amend-cron}", zone = "CET")
  public void retryAmendment() {
    List<String> brands = brandService.getRpaTransferredBrandsNames();
    log.info("Adding orders for amendment retry with statuses: {}, for brands: {}",
        RETRYABLE_AMENDMENT_STATUS_STATES, brands);
    afabOrderQueueRepository.addOrdersForAmendmentRetry(RETRYABLE_AMENDMENT_STATUS_STATES, brands);
    log.info("Orders amendment retry query executed successfully.");
  }

  private boolean isReplicationTaskAutoCreationOn() {
    return !Boolean.FALSE.equals(isReplicationAutoCreationOn);
  }

  @Scheduled(fixedDelayString = "${schedule.afab-queue-delay}000")
  @Transactional
  public void handleScheduledFixedDelayTaskOne() {
    handleQueueTaskFor(JobName.REPLICATE_ALPHA);
  }

  @Scheduled(fixedDelayString = "${schedule.afab-queue-delay}000")
  @Transactional
  public void handleScheduledFixedDelayTaskTwo() {
    handleQueueTaskFor(JobName.REPLICATE_BETA);
  }

  @Scheduled(fixedDelayString = "${schedule.afab-queue-delay}000")
  @Transactional
  public void handleScheduledFixedDelayTaskThree() {
    handleQueueTaskFor(JobName.AMEND_BETA);
  }

  @Scheduled(fixedDelayString = "${schedule.afab-queue-delay}000")
  @Transactional
  public void handleScheduledFixedDelayTaskFour() {
    handleQueueTaskFor(JobName.AMEND_ALPHA);
  }

  @Scheduled(fixedDelayString = "${schedule.afab-queue-delay}000")
  @Transactional
  public void handleScheduledFixedDelayTaskFive() {
    handleQueueTaskFor(JobName.CREATE_ALPHA);
  }

  @Scheduled(fixedDelayString = "${schedule.afab-queue-delay}000")
  @Transactional
  public void handleScheduledFixedDelayTaskSix() {
    handleQueueTaskFor(JobName.CREATE_BETA);
  }

  private void handleQueueTaskFor(JobName jobName) {
    queTaskService.handleQueueTaskFor(jobName);
  }
}
