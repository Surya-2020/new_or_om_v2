package com.mercedesbenz.om.rpa.service;

import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class QueTaskService {

  private static final LocalTime AFAB_DOWN_START_TIME = LocalTime.of(21, 0);
  private static final LocalTime AFAB_DOWN_END_TIME = LocalTime.of(23, 0);
  private static final LocalTime AFAB_DOWN_END_TIME_SUNDAY = LocalTime.of(23, 30);
  private static final ZoneId ZONE_ID = ZoneId.of("CET");

  private final JobExecutor jobExecutor;
  private final AfabOrderQueueService orderQueueService;
  private final Clock clock;

  public void handleQueueTaskFor(JobName jobName) {
    if (!isAFABDown()) {
      orderQueueService.getTaskFor(jobName)
                       .ifPresent(afabOrderQueue -> handleQueueTask(jobName, afabOrderQueue));
    }
  }

  private void handleQueueTask(JobName jobName, @NonNull AfabOrderQueue queueTask) {
    OrderJob job = new OrderJob(jobName, queueTask);
    jobExecutor.execute(job);
    orderQueueService.deleteQueueTask(queueTask);
  }

  public boolean isAFABDown() {
    LocalDateTime now = getNow();
    DayOfWeek day = now.getDayOfWeek();
    LocalTime localTime = now.toLocalTime();
    return (day == DayOfWeek.SATURDAY && localTime.isAfter(AFAB_DOWN_START_TIME))
        || (day == DayOfWeek.SUNDAY && localTime.isBefore(AFAB_DOWN_END_TIME_SUNDAY))
        || (localTime.isAfter(AFAB_DOWN_START_TIME) && localTime.isBefore(AFAB_DOWN_END_TIME));

  }

  private LocalDateTime getNow() {
    return LocalDateTime.now(clock.withZone(ZONE_ID));
  }
}
