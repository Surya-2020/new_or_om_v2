package com.mercedesbenz.om.rpa.service;

import static java.util.Objects.nonNull;

import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.repository.AfabOrderQueueRepository;
import com.mercedesbenz.om.rpa.property.JobProperty;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AfabOrderQueueService {

  private final AfabOrderQueueRepository afabOrderQueueRepository;
  private final JobProperty jobProperty;

  public Optional<AfabOrderQueue> getTaskFor(JobName jobName) {
    Optional<AfabOrderQueue> maybeAfabOrderQueue = Optional.empty();
    if (jobName.isActive(jobProperty)) {
      AfabOrderQueue mainQueueTask = getMainQueueTaskFor(jobName);
      if (nonNull(mainQueueTask)) {
        maybeAfabOrderQueue = Optional.of(mainQueueTask);
      } else {
        maybeAfabOrderQueue = Optional.ofNullable(getSecondaryQueueTaskFor(jobName));
      }
    }
    return maybeAfabOrderQueue;
  }

  private AfabOrderQueue getMainQueueTaskFor(JobName jobName) {
    return afabOrderQueueRepository.getNextInQueueFor(jobName.getOrdinalMainQueueTypes());
  }

  private AfabOrderQueue getSecondaryQueueTaskFor(JobName jobName) {
    return afabOrderQueueRepository.getNextInQueueFor(jobName.getOrdinalSecondaryQueueTypes());
  }

  public void deleteQueueTask(AfabOrderQueue queueTask) {
    log.info("Delete executed task from queue: {}", queueTask);
    afabOrderQueueRepository.delete(queueTask);
  }
}
