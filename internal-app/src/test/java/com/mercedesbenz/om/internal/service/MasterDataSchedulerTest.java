package com.mercedesbenz.om.internal.service;

import com.mercedesbenz.om.common.service.MasterDataService;
import com.mercedesbenz.om.internal.scheduler.MasterDataScheduler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class MasterDataSchedulerTest {

  @Mock
  private MasterDataService masterDataService;

  @InjectMocks
  private MasterDataScheduler scheduler;

  @Test
  void shouldNotifySalesKpiMonthlyReport() {
    doNothing().when(masterDataService).validate();
    scheduler.runNightlyPortfolioValidation();
    verify(masterDataService, times(1)).validate();
  }
}
