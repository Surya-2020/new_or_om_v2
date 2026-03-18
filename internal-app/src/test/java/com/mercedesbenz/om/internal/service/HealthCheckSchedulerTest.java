package com.mercedesbenz.om.internal.service;

import com.mercedesbenz.om.common.service.HealthCheckService;
import com.mercedesbenz.om.internal.scheduler.HealthCheckScheduler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class HealthCheckSchedulerTest {

  @Mock
  private HealthCheckService healthCheckService;

  @InjectMocks
  private HealthCheckScheduler scheduler;

  @Test
  void shouldNotifySalesKpiMonthlyReport() {
    doNothing().when(healthCheckService).checkHealth();
    scheduler.run();
    verify(healthCheckService, times(1)).checkHealth();
  }
}
