package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.dto.SystemStatusDto;
import com.mercedesbenz.om.common.entity.SystemStatus;
import com.mercedesbenz.om.common.exception.SystemDownException;
import com.mercedesbenz.om.common.repository.SystemStatusRepository;
import com.mercedesbenz.om.common.service.SystemStatusService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.ZonedDateTime;
import java.util.List;

@Slf4j
@AllArgsConstructor
@Service
public class SystemStatusServiceImpl implements SystemStatusService {

  private final SystemStatusRepository systemStatusRepository;
  private final Clock clock;

  @Override
  public SystemStatusDto getCurrentSystemStatus() {
      ZonedDateTime now = ZonedDateTime.now(clock);
      List<SystemStatus> statusList = systemStatusRepository.findByEndDatetimeGreaterThanEqualOrderByStartDatetimeAsc(now);
      if(statusList.isEmpty())
            return SystemStatusDto.builder().systemDown(false).systemDownNotice(false).build();

      SystemStatus systemStatus = statusList.get(0);
      ZonedDateTime start = systemStatus.getStartDatetime();
      ZonedDateTime end = systemStatus.getEndDatetime();
      int priorNoticeHours = systemStatus.getPriorNoticeHours();
      boolean systemDown = !now.isBefore(start) && !now.isAfter(end);
      boolean systemDownNotice = !now.isBefore(start.minusHours(priorNoticeHours)) && now.isBefore(start);
      log.info("Current time: {}, System Down Start time: {}, System Down End Time: {}, Prior notice hours {}", now, start, end, priorNoticeHours);
      return SystemStatusDto.builder()
              .systemDown(systemDown)
              .downtimeMessage(systemStatus.getDowntimeMessage())
              .systemDownNotice(systemDownNotice)
              .downtimePriorMessage(systemStatus.getDowntimePriorMessage())
              .build();

  }

    @Override
    public void validateSystemStatus() {
        var systemStatus = getCurrentSystemStatus();
        if(systemStatus.isSystemDown())
            throw new SystemDownException(systemStatus.getDowntimeMessage());
    }

}

