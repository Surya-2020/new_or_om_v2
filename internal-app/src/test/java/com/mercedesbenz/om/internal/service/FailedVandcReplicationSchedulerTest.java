package com.mercedesbenz.om.internal.service;

import com.mercedesbenz.om.common.service.FailedVandcReplicationService;
import com.mercedesbenz.om.internal.scheduler.FailedVandcReplicationScheduler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class FailedVandcReplicationSchedulerTest {

  @Mock
  private FailedVandcReplicationService failedVandcReplicationService;

  @InjectMocks
  private FailedVandcReplicationScheduler scheduler;

  @Test
  void shouldNotifySalesKpiMonthlyReport() {
    doNothing().when(failedVandcReplicationService).deleteOldEntries();
    scheduler.deleteOldEntries();
    verify(failedVandcReplicationService, times(1)).deleteOldEntries();
  }
}
